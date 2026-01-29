package com.connectifyapp.connectifyapp_backend.service;

import org.springframework.core.io.Resource;
import org.springframework.core.io.WritableResource;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class ByteRangeResource implements Resource, WritableResource {

    private final Resource delegate;
    private final long start;
    private final long end;

    public ByteRangeResource(Resource delegate, long start, long end) {
        this.delegate = delegate;
        this.start = start;
        this.end = end;
    }

    @Override
    public InputStream getInputStream() throws IOException {
        InputStream inputStream = delegate.getInputStream();
        inputStream.skip(start);
        return new LimitedInputStream(inputStream, end - start + 1);
    }

    @Override
    public boolean exists() {
        return delegate.exists();
    }

    @Override
    public boolean isReadable() {
        return delegate.isReadable();
    }

    @Override
    public boolean isOpen() {
        return delegate.isOpen();
    }

    @Override
    public boolean isFile() {
        return delegate.isFile();
    }

    @Override
    public java.net.URL getURL() throws IOException {
        return delegate.getURL();
    }

    @Override
    public java.net.URI getURI() throws IOException {
        return delegate.getURI();
    }

    @Override
    public java.io.File getFile() throws IOException {
        return delegate.getFile();
    }

    @Override
    public long contentLength() throws IOException {
        return end - start + 1;
    }

    @Override
    public long lastModified() throws IOException {
        return delegate.lastModified();
    }

    @Override
    public Resource createRelative(String relativePath) throws IOException {
        return delegate.createRelative(relativePath);
    }

    @Override
    public String getFilename() {
        return delegate.getFilename();
    }

    @Override
    public String getDescription() {
        return delegate.getDescription() + " [bytes " + start + "-" + end + "]";
    }

    @Override
    public OutputStream getOutputStream() throws IOException {
        if (delegate instanceof WritableResource) {
            return ((WritableResource) delegate).getOutputStream();
        }
        throw new IOException("Resource is not writable");
    }

    private static class LimitedInputStream extends InputStream {
        private final InputStream delegate;
        private long bytesRemaining;

        public LimitedInputStream(InputStream delegate, long maxBytes) {
            this.delegate = delegate;
            this.bytesRemaining = maxBytes;
        }

        @Override
        public int read() throws IOException {
            if (bytesRemaining <= 0) {
                return -1;
            }
            int result = delegate.read();
            if (result != -1) {
                bytesRemaining--;
            }
            return result;
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            if (bytesRemaining <= 0) {
                return -1;
            }
            int bytesToRead = (int) Math.min(len, bytesRemaining);
            int bytesRead = delegate.read(b, off, bytesToRead);
            if (bytesRead != -1) {
                bytesRemaining -= bytesRead;
            }
            return bytesRead;
        }

        @Override
        public void close() throws IOException {
            delegate.close();
        }
    }
}

