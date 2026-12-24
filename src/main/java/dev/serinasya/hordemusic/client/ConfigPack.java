package dev.serinasya.hordemusic.client;

import dev.serinasya.hordemusic.HordeMusic;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.AddPackFindersEvent;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ConfigPack {
    private static final Pattern SONG = Pattern.compile("(?i)^Horde_Music(\\d*)\\.ogg$");
    private static final Pattern PACKED = Pattern.compile("^horde_music(_\\d+)?\\.ogg$");

    public static volatile int songCount = 0;

    private ConfigPack() {}

    private record Song(Path path, long number) {}

    public static void onAddPacks(AddPackFindersEvent e) {
        if (e.getPackType() != PackType.CLIENT_RESOURCES) return;
        try {
            Path dir = FMLPaths.CONFIGDIR.get().resolve("hordemusic");
            Files.createDirectories(dir);
            List<Song> songs = findSongs(dir);
            Path pack = dir.resolve(".pack");
            Path assets = pack.resolve("assets").resolve("hordemusic");
            Path sounds = assets.resolve("sounds");
            Files.createDirectories(sounds);

            try (var st = Files.list(sounds)) {
                for (Path f : (Iterable<Path>) st::iterator) {
                    String name = f.getFileName().toString();
                    if (PACKED.matcher(name).matches()) {
                        boolean keep = false;
                        for (int i = 0; i < songs.size(); i++) if (name.equals("horde_music_" + i + ".ogg")) keep = true;
                        if (!keep) Files.deleteIfExists(f);
                    }
                }
            }

            StringBuilder json = new StringBuilder("{");
            boolean stream = songs.size() > 1;
            for (int i = 0; i < songs.size(); i++) {
                Path src = songs.get(i).path();
                Path dst = sounds.resolve("horde_music_" + i + ".ogg");
                if (!Files.exists(dst) || Files.size(dst) != Files.size(src)
                        || Files.getLastModifiedTime(dst).toMillis() != Files.getLastModifiedTime(src).toMillis()) {
                    Files.copy(src, dst, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.COPY_ATTRIBUTES);
                }
                if (i > 0) json.append(',');
                json.append("\"horde_music_").append(i).append("\":{\"sounds\":[{\"name\":\"hordemusic:horde_music_")
                        .append(i).append("\",\"stream\":").append(stream).append(",\"preload\":false}]}");
            }
            json.append('}');
            songCount = songs.size();
            if (songs.isEmpty()) {
                HordeMusic.LOG.info("[HordeMusic] No songs yet. Put Horde_Music.ogg (or Horde_Music1.ogg, Horde_Music2.ogg, ...) in {}", dir);
            } else {
                HordeMusic.LOG.info("[HordeMusic] {} song(s) found in {}", songs.size(), dir);
            }
            Files.writeString(assets.resolve("sounds.json"), json.toString(), StandardCharsets.UTF_8);
            Files.writeString(pack.resolve("pack.mcmeta"),
                    "{\"pack\":{\"description\":\"Horde Music (config)\",\"pack_format\":34}}", StandardCharsets.UTF_8);

            PackLocationInfo info = new PackLocationInfo("hordemusic_config", Component.literal("Horde Music (config)"),
                    PackSource.BUILT_IN, Optional.empty());
            Pack p = Pack.readMetaAndCreate(info, new PathPackResources.PathResourcesSupplier(pack),
                    PackType.CLIENT_RESOURCES, new PackSelectionConfig(true, Pack.Position.TOP, false));
            if (p != null) e.addRepositorySource(consumer -> consumer.accept(p));
        } catch (IOException ex) {
            HordeMusic.LOG.error("[HordeMusic] Failed to prepare the song pack", ex);
        }
    }

    private static List<Song> findSongs(Path dir) throws IOException {
        List<Song> out = new ArrayList<>();
        try (var st = Files.list(dir)) {
            for (Path f : (Iterable<Path>) st::iterator) {
                if (!Files.isRegularFile(f)) continue;
                Matcher m = SONG.matcher(f.getFileName().toString());
                if (!m.matches()) continue;
                String digits = m.group(1);
                long num = digits.isEmpty() ? -1 : parse(digits);
                out.add(new Song(f, num));
            }
        }
        out.sort(Comparator.comparingLong(Song::number).thenComparing(s -> s.path().getFileName().toString().toLowerCase()));
        return out;
    }

    private static long parse(String digits) {
        try { return Long.parseLong(digits); } catch (NumberFormatException e) { return Long.MAX_VALUE; }
    }
}
