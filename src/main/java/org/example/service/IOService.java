package org.example.service;

import org.example.exception.ArrayReadException;
import org.example.exception.FileOperationException;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class IOService {

    public static void writeIntArrayBinary(int[] array, String filename)
            throws FileOperationException {
        if (array == null) throw new FileOperationException("Массив не может быть null");
        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(filename))) {
            for (int v : array) dos.writeInt(v);
        } catch (IOException e) {
            throw new FileOperationException("Ошибка записи в файл: " + filename, e);
        }
    }

    public static void readIntArrayBinary(int[] array, String filename)
            throws ArrayReadException, FileOperationException {
        if (array == null) throw new ArrayReadException("Массив для чтения не может быть null");
        try (DataInputStream dis = new DataInputStream(new FileInputStream(filename))) {
            for (int i = 0; i < array.length; i++) {
                array[i] = dis.readInt();
            }
        } catch (EOFException e) {
            throw new ArrayReadException("Недостаточно данных в файле для массива длиной " + array.length, e);
        } catch (IOException e) {
            throw new FileOperationException("Ошибка чтения файла: " + filename, e);
        }
    }

    public static void writeIntArrayText(int[] array, String filename)
            throws FileOperationException {
        if (array == null) throw new FileOperationException("Массив не может быть null");
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            for (int i = 0; i < array.length; i++) {
                if (i > 0) pw.print(' ');
                pw.print(array[i]);
            }
        } catch (IOException e) {
            throw new FileOperationException("Ошибка записи в файл: " + filename, e);
        }
    }

    public static void readIntArrayText(int[] array, String filename)
            throws ArrayReadException, FileOperationException {
        if (array == null) throw new ArrayReadException("Массив для чтения не может быть null");
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
        } catch (IOException e) {
            throw new FileOperationException("Ошибка чтения файла: " + filename, e);
        }
        String[] parts = sb.toString().trim().split("\\s+");
        if (parts.length < array.length) {
            throw new ArrayReadException("Файл содержит " + parts.length + " чисел, необходимо " + array.length);
        }
        try {
            for (int i = 0; i < array.length; i++) {
                array[i] = Integer.parseInt(parts[i]);
            }
        } catch (NumberFormatException e) {
            throw new ArrayReadException("Некорректное число в файле", e);
        }
    }

    public static void readIntArrayFromPosition(int[] array, String filename, long position)
            throws ArrayReadException, FileOperationException {
        if (array == null) throw new ArrayReadException("Массив для чтения не может быть null");
        try (RandomAccessFile raf = new RandomAccessFile(filename, "r")) {
            long requiredBytes = (long) array.length * Integer.BYTES;
            if (position < 0 || position + requiredBytes > raf.length()) {
                throw new ArrayReadException("Недопустимая позиция " + position +
                        " (файл: " + raf.length() + " байт, нужно " + requiredBytes + " байт)");
            }
            raf.seek(position);
            for (int i = 0; i < array.length; i++) {
                array[i] = raf.readInt();
            }
        } catch (IOException e) {
            throw new FileOperationException("Ошибка RandomAccessFile: " + filename, e);
        }
    }

    public static List<File> listFilesByExtension(String directoryPath, String extension)
            throws FileOperationException {
        File dir = new File(directoryPath);
        if (!dir.exists()) throw new FileOperationException("Каталог не существует: " + directoryPath);
        if (!dir.isDirectory()) throw new FileOperationException("Не каталог: " + directoryPath);
        String ext = extension.startsWith(".") ? extension : "." + extension;
        File[] files = dir.listFiles();
        if (files == null) throw new FileOperationException("Нет доступа к каталогу: " + directoryPath);
        List<File> result = new ArrayList<>();
        for (File f : files) {
            if (f.isFile() && f.getName().toLowerCase().endsWith(ext.toLowerCase())) {
                result.add(f);
            }
        }
        return result;
    }
}