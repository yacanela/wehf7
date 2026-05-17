package service;

import org.example.exception.ArrayReadException;
import org.example.exception.FileOperationException;
import org.example.model.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.*;
import java.io.*;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class AllTests {

    private static final String BIN_FILE = "test_bin.dat";
    private static final String TEXT_FILE = "test_text.txt";
    private static final String RAF_FILE = "test_raf.bin";
    private static final String TEST_DIR = "test_ext_dir";

    @BeforeEach
    void setUp() throws IOException {
        new File(TEST_DIR).mkdir();
        new File(TEST_DIR, "a.txt").createNewFile();
        new File(TEST_DIR, "b.TXT").createNewFile();
        new File(TEST_DIR, "c.pdf").createNewFile();
        new File(TEST_DIR, "subdir").mkdir();
        new File(TEST_DIR, "subdir/d.txt").createNewFile();

        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(RAF_FILE))) {
            for (int i = 1; i <= 10; i++) dos.writeInt(i * 100);
        }
    }

    @AfterEach
    void cleanUp() {
        new File(BIN_FILE).delete();
        new File(TEXT_FILE).delete();
        new File(RAF_FILE).delete();
        deleteRecursively(new File(TEST_DIR));
    }

    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) for (File c : children) deleteRecursively(c);
        }
        f.delete();
    }

    // ==================== ЗАДАНИЕ 1-4: IOService ====================

    @Test
    void testWriteBinary_typical() throws Exception {
        int[] original = {10, -20, 300, 0, 12345};
        IOService.writeIntArrayBinary(original, BIN_FILE);
        assertTrue(new File(BIN_FILE).exists());
        try (DataInputStream dis = new DataInputStream(new FileInputStream(BIN_FILE))) {
            for (int v : original) assertEquals(v, dis.readInt());
        }
    }

    @Test
    void testWriteBinary_emptyArray() throws Exception {
        int[] empty = {};
        IOService.writeIntArrayBinary(empty, BIN_FILE);
        assertEquals(0, new File(BIN_FILE).length());
    }

    @Test
    void testWriteBinary_singleElement() throws Exception {
        int[] single = {42};
        IOService.writeIntArrayBinary(single, BIN_FILE);
        try (DataInputStream dis = new DataInputStream(new FileInputStream(BIN_FILE))) {
            assertEquals(42, dis.readInt());
        }
    }

    @Test
    void testWriteBinary_largeNumbers() throws Exception {
        int[] large = {Integer.MAX_VALUE, Integer.MIN_VALUE};
        IOService.writeIntArrayBinary(large, BIN_FILE);
        try (DataInputStream dis = new DataInputStream(new FileInputStream(BIN_FILE))) {
            assertEquals(Integer.MAX_VALUE, dis.readInt());
            assertEquals(Integer.MIN_VALUE, dis.readInt());
        }
    }

    @Test
    void testWriteBinary_exceptions() {
        assertThrows(FileOperationException.class,
                () -> IOService.writeIntArrayBinary(null, BIN_FILE));
        File dir = new File(TEST_DIR);
        assertThrows(FileOperationException.class,
                () -> IOService.writeIntArrayBinary(new int[1], dir.getPath()));
    }

    @Test
    void testReadBinary_typical() throws Exception {
        int[] original = {10, -20, 300, 0, 12345};
        IOService.writeIntArrayBinary(original, BIN_FILE);
        int[] read = new int[original.length];
        IOService.readIntArrayBinary(read, BIN_FILE);
        assertArrayEquals(original, read);
    }

    @Test
    void testReadBinary_emptyArray() throws Exception {
        IOService.writeIntArrayBinary(new int[]{}, BIN_FILE);
        int[] read = new int[0];
        IOService.readIntArrayBinary(read, BIN_FILE);
        assertArrayEquals(new int[]{}, read);
    }

    @Test
    void testReadBinary_partialFile() throws Exception {
        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(BIN_FILE))) {
            dos.writeInt(1);
            dos.writeInt(2);
        }
        int[] arr = new int[2];
        IOService.readIntArrayBinary(arr, BIN_FILE);
        assertArrayEquals(new int[]{1, 2}, arr);
    }

    @Test
    void testReadBinary_afterWriteMultipleTimes() throws Exception {
        int[] first = {1, 2, 3};
        int[] second = {4, 5, 6};
        IOService.writeIntArrayBinary(first, BIN_FILE);
        IOService.writeIntArrayBinary(second, BIN_FILE);
        int[] read = new int[3];
        IOService.readIntArrayBinary(read, BIN_FILE);
        assertArrayEquals(second, read);
    }

    @Test
    void testReadBinary_exceptions() throws Exception {
        assertThrows(ArrayReadException.class,
                () -> IOService.readIntArrayBinary(null, BIN_FILE));
        assertThrows(FileOperationException.class,
                () -> IOService.readIntArrayBinary(new int[1], "missing.dat"));
        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(BIN_FILE))) {
            dos.writeInt(100);
        }
        int[] arr = new int[2];
        assertThrows(ArrayReadException.class,
                () -> IOService.readIntArrayBinary(arr, BIN_FILE));
    }

    @Test
    void testWriteText_typical() throws Exception {
        int[] original = {1, 2, 3, 4, 5};
        IOService.writeIntArrayText(original, TEXT_FILE);
        String content = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(TEXT_FILE)));
        assertEquals("1 2 3 4 5", content.trim());
    }

    @Test
    void testWriteText_emptyArray() throws Exception {
        IOService.writeIntArrayText(new int[]{}, TEXT_FILE);
        assertEquals(0, new File(TEXT_FILE).length());
    }

    @Test
    void testWriteText_negativeAndZero() throws Exception {
        int[] arr = {-10, 0, -1};
        IOService.writeIntArrayText(arr, TEXT_FILE);
        String content = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(TEXT_FILE)));
        assertEquals("-10 0 -1", content.trim());
    }

    @Test
    void testWriteText_largeFile() throws Exception {
        int[] large = new int[1000];
        for (int i = 0; i < large.length; i++) large[i] = i;
        IOService.writeIntArrayText(large, TEXT_FILE);
        assertTrue(new File(TEXT_FILE).length() > 0);
    }

    @Test
    void testWriteText_exceptions() {
        assertThrows(FileOperationException.class,
                () -> IOService.writeIntArrayText(null, TEXT_FILE));
        assertThrows(FileOperationException.class,
                () -> IOService.writeIntArrayText(new int[1], TEST_DIR + "/nosuch/subdir/file.txt"));
    }

    @Test
    void testReadText_typical() throws Exception {
        int[] original = {10, 20, 30};
        IOService.writeIntArrayText(original, TEXT_FILE);
        int[] read = new int[3];
        IOService.readIntArrayText(read, TEXT_FILE);
        assertArrayEquals(original, read);
    }

    @Test
    void testReadText_withExtraSpaces() throws Exception {
        try (PrintWriter pw = new PrintWriter(new FileWriter(TEXT_FILE))) {
            pw.print(" 100   200   300 ");
        }
        int[] read = new int[3];
        IOService.readIntArrayText(read, TEXT_FILE);
        assertArrayEquals(new int[]{100, 200, 300}, read);
    }

    @Test
    void testReadText_singleNumber() throws Exception {
        try (PrintWriter pw = new PrintWriter(new FileWriter(TEXT_FILE))) {
            pw.print("42");
        }
        int[] read = new int[1];
        IOService.readIntArrayText(read, TEXT_FILE);
        assertEquals(42, read[0]);
    }

    @Test
    void testReadText_allowLargerFileThanNeeded() throws Exception {
        try (PrintWriter pw = new PrintWriter(new FileWriter(TEXT_FILE))) {
            pw.print("1 2 3 4 5 6");
        }
        int[] read = new int[3];
        IOService.readIntArrayText(read, TEXT_FILE);
        assertArrayEquals(new int[]{1, 2, 3}, read);
    }

    @Test
    void testReadText_exceptions() throws Exception {
        assertThrows(ArrayReadException.class,
                () -> IOService.readIntArrayText(null, TEXT_FILE));
        assertThrows(FileOperationException.class,
                () -> IOService.readIntArrayText(new int[1], "missing.txt"));
        try (PrintWriter pw = new PrintWriter(new FileWriter(TEXT_FILE))) {
            pw.print("10 20");
        }
        int[] arr = new int[3];
        assertThrows(ArrayReadException.class,
                () -> IOService.readIntArrayText(arr, TEXT_FILE));
        try (PrintWriter pw = new PrintWriter(new FileWriter(TEXT_FILE))) {
            pw.print("10 abc 30");
        }
        assertThrows(ArrayReadException.class,
                () -> IOService.readIntArrayText(new int[3], TEXT_FILE));
    }

    @Test
    void testRAF_readFromStart() throws Exception {
        int[] target = new int[3];
        IOService.readIntArrayFromPosition(target, RAF_FILE, 0);
        assertArrayEquals(new int[]{100, 200, 300}, target);
    }

    @Test
    void testRAF_readFromMiddle() throws Exception {
        int[] target = new int[2];
        IOService.readIntArrayFromPosition(target, RAF_FILE, 8);
        assertArrayEquals(new int[]{300, 400}, target);
    }

    @Test
    void testRAF_readLastElement() throws Exception {
        int[] target = new int[1];
        IOService.readIntArrayFromPosition(target, RAF_FILE, 36);
        assertArrayEquals(new int[]{1000}, target);
    }

    @Test
    void testRAF_readEmptyArray() throws Exception {
        int[] target = new int[0];
        IOService.readIntArrayFromPosition(target, RAF_FILE, 0);
        assertArrayEquals(new int[]{}, target);
    }

    @Test
    void testRAF_exceptions() throws Exception {
        assertThrows(ArrayReadException.class,
                () -> IOService.readIntArrayFromPosition(null, RAF_FILE, 0));
        assertThrows(FileOperationException.class,
                () -> IOService.readIntArrayFromPosition(new int[1], "missing.raf", 0));
        int[] arr = new int[1];
        assertThrows(ArrayReadException.class,
                () -> IOService.readIntArrayFromPosition(arr, RAF_FILE, 100));
        assertThrows(ArrayReadException.class,
                () -> IOService.readIntArrayFromPosition(arr, RAF_FILE, -5));
        assertThrows(ArrayReadException.class,
                () -> IOService.readIntArrayFromPosition(new int[5], RAF_FILE, 32));
    }

    @Test
    void testListFiles_typical() throws Exception {
        List<File> files = IOService.listFilesByExtension(TEST_DIR, "txt");
        assertEquals(2, files.size());
        assertTrue(files.stream().allMatch(f -> f.getName().toLowerCase().endsWith(".txt")));
    }

    @Test
    void testListFiles_caseInsensitive() throws Exception {
        List<File> files = IOService.listFilesByExtension(TEST_DIR, "TXT");
        assertEquals(2, files.size());
    }

    @Test
    void testListFiles_extensionWithDot() throws Exception {
        List<File> files = IOService.listFilesByExtension(TEST_DIR, ".txt");
        assertEquals(2, files.size());
    }

    @Test
    void testListFiles_noMatching() throws Exception {
        List<File> files = IOService.listFilesByExtension(TEST_DIR, "xml");
        assertTrue(files.isEmpty());
    }

    @Test
    void testListFiles_exceptions() {
        assertThrows(FileOperationException.class,
                () -> IOService.listFilesByExtension("nosuchdir", "txt"));
        File f = new File(TEST_DIR, "temp.txt");
        try {
            f.createNewFile();
            assertThrows(FileOperationException.class,
                    () -> IOService.listFilesByExtension(f.getPath(), "txt"));
        } catch (IOException e) {
            fail("Setup failed");
        }
    }

    // ==================== ЗАДАНИЕ 6: HouseSerializationService ====================

    private House createTestHouse() {
        Person head = new Person("Иванов", "Иван", "Иванович", LocalDate.of(1970,1,1));
        House h = new House("123:456", "ул. Ленина, 1", head);
        Flat f1 = new Flat(1, 45.5);
        f1.addOwner(new Person("Петров", "Петр", "Петрович", LocalDate.of(1980,2,2)));
        h.addFlat(f1);
        return h;
    }

    @Test
    void testSerializeDeserialize_success() throws Exception {
        House original = createTestHouse();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        HouseSerializationService.serializeHouse(original, baos);
        House deserialized = HouseSerializationService.deserializeHouse(new ByteArrayInputStream(baos.toByteArray()));
        assertEquals(original, deserialized);
    }

    @Test
    void testSerializeDeserialize_emptyFlats() throws Exception {
        House empty = new House("000", "Empty St.", new Person("A", "B", "C", LocalDate.now()));
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        HouseSerializationService.serializeHouse(empty, baos);
        House result = HouseSerializationService.deserializeHouse(new ByteArrayInputStream(baos.toByteArray()));
        assertEquals(empty, result);
    }

    @Test
    void testSerializeDeserialize_multipleFlatsOwners() throws Exception {
        Person head = new Person("Сидоров", "Сидор", "Сидорович", LocalDate.of(1965,5,5));
        House house = new House("H-777", "Адрес", head);
        Flat f1 = new Flat(10, 80.0);
        f1.addOwner(new Person("Owner1", "One", "O", LocalDate.of(1990,1,1)));
        f1.addOwner(new Person("Owner2", "Two", "T", LocalDate.of(1991,2,2)));
        house.addFlat(f1);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        HouseSerializationService.serializeHouse(house, baos);
        House result = HouseSerializationService.deserializeHouse(new ByteArrayInputStream(baos.toByteArray()));
        assertEquals(house, result);
    }

    @Test
    void testSerializeDeserialize_withNullFields() throws Exception {
        Person head = new Person(null, null, null, null);
        House house = new House("nullTest", null, head);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        HouseSerializationService.serializeHouse(house, baos);
        House result = HouseSerializationService.deserializeHouse(new ByteArrayInputStream(baos.toByteArray()));
        assertEquals(house, result);
    }

    @Test
    void testSerializationExceptions() {
        House original = createTestHouse();
        assertThrows(IllegalArgumentException.class,
                () -> HouseSerializationService.serializeHouse(null, new ByteArrayOutputStream()));
        assertThrows(EOFException.class,
                () -> HouseSerializationService.deserializeHouse(new ByteArrayInputStream(new byte[0])));
        ByteArrayInputStream bad = new ByteArrayInputStream("not serialized".getBytes());
        assertThrows(IOException.class,
                () -> HouseSerializationService.deserializeHouse(bad));
        assertThrows(NullPointerException.class,
                () -> HouseSerializationService.deserializeHouse(null));
        assertThrows(NullPointerException.class,
                () -> HouseSerializationService.serializeHouse(original, null));
    }

    // ==================== ЗАДАНИЕ 8: HouseJacksonService ====================

    private House createTestHouseForJackson() {
        Person head = new Person("Смирнов", "Алексей", "Викторович", LocalDate.of(1975,5,15));
        House h = new House("ABC-001", "Невский пр., 10", head);
        Flat flat = new Flat(101, 85.3);
        flat.addOwner(new Person("Васильева", "Елена", "Петровна", LocalDate.of(1982,8,20)));
        h.addFlat(flat);
        return h;
    }

    @Test
    void testToJson_valid() throws Exception {
        House original = createTestHouseForJackson();
        String json = HouseJacksonService.houseToJson(original);
        assertNotNull(json);
        assertTrue(json.contains("ABC-001"));
        assertTrue(json.contains("Невский пр., 10"));
        assertTrue(json.contains("85.3"));
    }

    @Test
    void testFromJson_valid() throws Exception {
        House original = createTestHouseForJackson();
        String json = HouseJacksonService.houseToJson(original);
        House deserialized = HouseJacksonService.jsonToHouse(json);
        assertEquals(original, deserialized);
    }

    @Test
    void testRoundTrip_emptyHouse() throws Exception {
        Person head = new Person("No", "Name", null, null);
        House house = new House("", "", head);
        String json = HouseJacksonService.houseToJson(house);
        House result = HouseJacksonService.jsonToHouse(json);
        assertEquals(house, result);
    }

    @Test
    void testToJson_houseWithManyFlats() throws Exception {
        Person head = new Person("A", "B", "C", LocalDate.of(2000,1,1));
        House house = new House("MULTI", "Street", head);
        for (int i = 1; i <= 10; i++) {
            Flat f = new Flat(i, i * 10.0);
            f.addOwner(new Person("Owner" + i, "Name" + i, "Patr" + i, LocalDate.of(1990,1,1)));
            house.addFlat(f);
        }
        String json = HouseJacksonService.houseToJson(house);
        House result = HouseJacksonService.jsonToHouse(json);
        assertEquals(house, result);
    }

    @Test
    void testJacksonExceptions() {
        assertThrows(IllegalArgumentException.class,
                () -> HouseJacksonService.houseToJson(null));
        assertThrows(IllegalArgumentException.class,
                () -> HouseJacksonService.jsonToHouse(""));
        assertThrows(JsonProcessingException.class,
                () -> HouseJacksonService.jsonToHouse("{not json}"));
        assertThrows(JsonProcessingException.class,
                () -> HouseJacksonService.jsonToHouse("{\"wrong\":123}"));
        assertThrows(IllegalArgumentException.class,
                () -> HouseJacksonService.jsonToHouse(null));
    }
}