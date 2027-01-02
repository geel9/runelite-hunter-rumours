package com.geel.hunterrumours.blocklist;

import com.geel.hunterrumours.enums.Hunter;
import com.geel.hunterrumours.enums.Rumour;
import org.junit.Test;

import java.util.EnumMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.fail;

public class BlocklistCodecTest
{
    @Test
    public void rejectsInvalidVersionsDuplicateKeysAndUneditableAssignments()
    {
        BlocklistCodec codec = new BlocklistCodec();
        String valid = codec.exportList(CustomBlocklist.create("Shared", Hunter.ADEPT_CERVUS,
                Map.of(Hunter.NOVICE_GILMAN, Rumour.PYRE_FOX)));
        for (String invalid : new String[] {
                valid.replace("Shared", "Hunter\\'s list"),
                valid.replace("\"version\":1", "\"version\":1.5"),
                valid.replace("\"version\":1", "\"version\":2"),
                valid.replace("\"name\"", "\"name\":\"X\",\"name\""),
                valid.replace("\"PYRE_FOX\"", "\"PYRE_FOX\",\"NOVICE_GILMAN\":\"DARK_KEBBIT\""),
                valid.replace("\"PYRE_FOX\"", "\"PYRE_FOX\",\"ADEPT_ORNUS\":\"PYRE_FOX\""),
                valid.replace("NOVICE_GILMAN", "UNKNOWN_HUNTER"),
                valid.replace("PYRE_FOX", "UNKNOWN_RUMOUR"),
                valid.replace("PYRE_FOX", "NONE"),
                valid.replace("NOVICE_GILMAN", "EXPERT_TECO").replace("PYRE_FOX", "DARK_KEBBIT"),
                valid.replace("PYRE_FOX", "RED_SALAMANDER"),
                valid.replace("\"blocks\"", "blocks"),
                valid + " ".repeat(BlocklistCodec.MAX_IMPORT_LENGTH) })
        {
            try
            {
                codec.importList(invalid);
                fail("Accepted invalid import: " + invalid.trim());
            }
            catch (IllegalArgumentException expected)
            {
                assertFalse(expected.getMessage().isEmpty());
            }
        }
    }

    @Test
    public void exportImportRoundTripCreatesANewIdentity()
    {
        Map<Hunter, Rumour> blocks = new EnumMap<>(Hunter.class);
        blocks.put(Hunter.NOVICE_GILMAN, Rumour.PYRE_FOX);
        blocks.put(Hunter.ADEPT_ORNUS, Rumour.SABRE_TOOTHED_KEBBIT);
        CustomBlocklist original = CustomBlocklist.create("Cervus list", Hunter.ADEPT_CERVUS, blocks);

        BlocklistCodec codec = new BlocklistCodec();
        String exported = codec.exportList(original);
        CustomBlocklist imported = codec.importList(exported);

        assertFalse(exported.contains(original.getId()));
        assertNotEquals(original.getId(), imported.getId());
        assertEquals(original.getName(), imported.getName());
        assertEquals(original.getBlocks(), imported.getBlocks());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsUnknownFields()
    {
        new BlocklistCodec().importList("{\"format\":\"hunter-rumours-blocklist\",\"version\":1,"
                + "\"name\":\"x\",\"activeHunter\":\"ADEPT_CERVUS\",\"blocks\":{},\"surprise\":true}");
    }
}
