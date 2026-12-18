

package com.apiwatch.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Flow;
import java.util.concurrent.atomic.AtomicBoolean;

public class LimitedBodyHandler
        implements HttpResponse.BodyHandler<byte[]> {

    private final int maxSize;

    private final AtomicBoolean responseTooLarge =
            new AtomicBoolean(false);

    public LimitedBodyHandler(int maxSize) {

        if (maxSize <= 0) {
            throw new IllegalArgumentException(
                    "Maximum response size must be positive"
            );
        }

        this.maxSize = maxSize;
    }

    public boolean isResponseTooLarge() {
        return responseTooLarge.get();
    }

    @Override
    public HttpResponse.BodySubscriber<byte[]> apply(
            HttpResponse.ResponseInfo responseInfo) {

        responseInfo.headers()
                .firstValueAsLong("Content-Length")
                .ifPresent(length -> {

                    if (length > maxSize) {
                        responseTooLarge.set(true);
                    }
                });

        return new LimitedBodySubscriber(
                maxSize,
                responseTooLarge
        );
    }

    private static class LimitedBodySubscriber
            implements HttpResponse.BodySubscriber<byte[]> {

        private final int maxSize;
        private final AtomicBoolean responseTooLarge;

        private final ByteArrayOutputStream outputStream =
                new ByteArrayOutputStream();

        private final CompletableFuture<byte[]> bodyFuture =
                new CompletableFuture<>();

        private Flow.Subscription subscription;

        private int totalBytes = 0;

        LimitedBodySubscriber(
                int maxSize,
                AtomicBoolean responseTooLarge) {

            this.maxSize = maxSize;
            this.responseTooLarge = responseTooLarge;
        }

        @Override
        public CompletionStage<byte[]> getBody() {
            return bodyFuture;
        }

        @Override
        public void onSubscribe(Flow.Subscription subscription) {

            this.subscription = subscription;

            if (responseTooLarge.get()) {

                subscription.cancel();

                bodyFuture.completeExceptionally(
                        new ResponseTooLargeException()
                );

                return;
            }

            subscription.request(1);
        }

        @Override
        public void onNext(List<ByteBuffer> buffers) {

            if (bodyFuture.isDone()) {
                return;
            }

            try {

                for (ByteBuffer buffer : buffers) {

                    int remaining = buffer.remaining();

                    if (remaining > maxSize - totalBytes) {

                        responseTooLarge.set(true);

                        subscription.cancel();

                        bodyFuture.completeExceptionally(
                                new ResponseTooLargeException()
                        );

                        return;
                    }

                    byte[] bytes = new byte[remaining];

                    buffer.get(bytes);

                    // Java 21: avoids checked IOException.
                    outputStream.writeBytes(bytes);

                    totalBytes += remaining;
                }

                subscription.request(1);

            } catch (RuntimeException exception) {

                subscription.cancel();

                bodyFuture.completeExceptionally(exception);
            }
        }

        @Override
        public void onError(Throwable throwable) {
            bodyFuture.completeExceptionally(throwable);
        }

        @Override
        public void onComplete() {

            if (!bodyFuture.isDone()) {
                bodyFuture.complete(outputStream.toByteArray());
            }
        }
    }

    public static class ResponseTooLargeException
            extends IOException {

        public ResponseTooLargeException() {
            super("Response exceeded maximum allowed size");
        }
    }
}
