package com.smartcity360.decorator;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/** Concrete decorator: GZIP-compresses the payload (output is Base64 text). */
public class CompressionDecorator extends StreamDecorator {

    public CompressionDecorator(DataStream wrapped) {
        super(wrapped);
    }

    @Override
    public String transmit(String data) {
        return wrapped.transmit(compress(data));
    }

    @Override
    protected String layerName() {
        return "Compression(GZIP)";
    }

    public static String compress(String data) {
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             GZIPOutputStream gz = new GZIPOutputStream(bos)) {
            gz.write(data.getBytes(StandardCharsets.UTF_8));
            gz.finish();
            gz.flush();
            return Base64.getEncoder().encodeToString(bos.toByteArray());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static String decompress(String payload) {
        try (GZIPInputStream gz = new GZIPInputStream(
                new ByteArrayInputStream(Base64.getDecoder().decode(payload)))) {
            return new String(gz.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
