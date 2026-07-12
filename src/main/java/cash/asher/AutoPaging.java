package cash.asher;

import java.util.List;
import java.util.function.IntFunction;
import java.util.stream.Stream;

/**
 * Builds a lazy {@link Stream} that transparently walks every page of a list endpoint,
 * starting at {@code startPage} and incrementing until an empty page is returned. Because
 * {@link Stream#iterate} and {@link Stream#takeWhile} are both lazy, pages are only fetched as
 * the caller consumes the stream.
 */
final class AutoPaging {

    private AutoPaging() {
    }

    static <T> Stream<T> stream(int startPage, IntFunction<List<T>> pageFetcher) {
        return Stream.iterate(startPage, page -> page + 1)
                .map(pageFetcher::apply)
                .takeWhile(page -> !page.isEmpty())
                .flatMap(List::stream);
    }
}
