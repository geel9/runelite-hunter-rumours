package com.geel.hunterrumours.blocklist;

import com.geel.hunterrumours.enums.Hunter;
import com.geel.hunterrumours.enums.Rumour;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;

import java.io.IOException;
import java.io.StringReader;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Versioned JSON codec for saved and shared blocklists. */
public final class BlocklistCodec
{
    public static final String FORMAT = "hunter-rumours-blocklist";
    public static final int MAX_IMPORT_LENGTH = 32_768;
    private static final Set<String> FIELDS = Set.of("format", "version", "name", "activeHunter", "blocks");
    private static final Gson GSON = new Gson();

    public String exportList(CustomBlocklist list)
    {
        return GSON.toJson(toJson(list, false));
    }

    public String serialize(CustomBlocklist list)
    {
        return GSON.toJson(toJson(list, true));
    }

    public CustomBlocklist importList(String json)
    {
        return parse(json, false);
    }

    public CustomBlocklist deserialize(String json)
    {
        return parse(json, true);
    }

    private JsonObject toJson(CustomBlocklist list, boolean includeId)
    {
        JsonObject root = new JsonObject();
        root.addProperty("format", FORMAT);
        root.addProperty("version", CustomBlocklist.CURRENT_VERSION);
        if (includeId)
        {
            root.addProperty("id", list.getId());
        }
        root.addProperty("name", list.getName());
        root.addProperty("activeHunter", list.getActiveHunter().name());
        JsonObject blocks = new JsonObject();
        for (Map.Entry<Hunter, Rumour> entry : list.getBlocks().entrySet())
        {
            blocks.addProperty(entry.getKey().name(), HunterAssignments.canonical(entry.getValue()).name());
        }
        root.add("blocks", blocks);
        return root;
    }

    private CustomBlocklist parse(String json, boolean requireId)
    {
        if (json == null || json.trim().isEmpty())
        {
            throw new IllegalArgumentException("Blocklist JSON is empty");
        }
        if (json.length() > MAX_IMPORT_LENGTH)
        {
            throw new IllegalArgumentException("Blocklist JSON is too large");
        }

        // Bundled Gson also accepts non-JSON escapes such as a backslash before an apostrophe.
        for (int i = 0; i < json.length() - 1; i++)
        {
            if (json.charAt(i) == '\\' && "\"\\/bfnrtu".indexOf(json.charAt(++i)) < 0)
            {
                throw new IllegalArgumentException("Invalid escape in blocklist JSON");
            }
        }

        // Read the two objects directly. A JSON tree would silently overwrite duplicate names.
        try (JsonReader reader = new JsonReader(new StringReader(json)))
        {
            Map<String, String> fields = new HashMap<>();
            Map<Hunter, Rumour> blocks = new EnumMap<>(Hunter.class);
            reader.beginObject();
            while (reader.hasNext())
            {
                String field = reader.nextName();
                if (!FIELDS.contains(field) && !(requireId && field.equals("id")))
                {
                    throw new IllegalArgumentException("Unknown blocklist field: " + field);
                }
                if (fields.containsKey(field))
                {
                    throw new IllegalArgumentException("Duplicate blocklist field: " + field);
                }
                if (field.equals("blocks"))
                {
                    fields.put(field, "");
                    reader.beginObject();
                    while (reader.hasNext())
                    {
                        Hunter holder = Hunter.valueOf(reader.nextName());
                        Rumour target = Rumour.valueOf(readString(reader, "rumour"));
                        if (blocks.put(holder, target) != null)
                        {
                            throw new IllegalArgumentException("Duplicate block for " + holder.getCommonName());
                        }
                    }
                    reader.endObject();
                }
                else if (field.equals("version"))
                {
                    if (reader.peek() != JsonToken.NUMBER
                            || !Integer.toString(CustomBlocklist.CURRENT_VERSION).equals(reader.nextString()))
                    {
                        throw new IllegalArgumentException("Unsupported blocklist version");
                    }
                    fields.put(field, "");
                }
                else
                {
                    fields.put(field, readString(reader, field));
                }
            }
            reader.endObject();
            if (reader.peek() != JsonToken.END_DOCUMENT || !fields.keySet().containsAll(FIELDS))
            {
                throw new IllegalArgumentException("Expected one complete blocklist");
            }
            if (!FORMAT.equals(fields.get("format")))
            {
                throw new IllegalArgumentException("This is not a Hunter Rumours blocklist");
            }
            String id = requireId ? fields.get("id") : UUID.randomUUID().toString();
            return new CustomBlocklist(id, fields.get("name"), Hunter.valueOf(fields.get("activeHunter")), blocks);
        }
        catch (IOException | IllegalStateException ex)
        {
            throw new IllegalArgumentException("Invalid blocklist JSON", ex);
        }
    }

    private static String readString(JsonReader reader, String field) throws IOException
    {
        if (reader.peek() != JsonToken.STRING)
        {
            throw new IllegalArgumentException("Expected a text value for " + field);
        }
        return reader.nextString();
    }
}
