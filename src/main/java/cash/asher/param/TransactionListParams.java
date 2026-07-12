package cash.asher.param;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Query parameters for {@code Transactions.list} / {@code listAutoPaging}.
 *
 * @param page     1-indexed page number, nullable (defaults to 1 server-side)
 * @param limit    page size, nullable (defaults to 20 server-side, max 100)
 * @param status   exact-match status filter, nullable
 * @param search   free-text search against tx hash / customer / etc., nullable
 * @param dateFrom ISO date string ({@code YYYY-MM-DD}), nullable
 * @param dateTo   ISO date string ({@code YYYY-MM-DD}), nullable
 */
public record TransactionListParams(
        Integer page,
        Integer limit,
        String status,
        String search,
        String dateFrom,
        String dateTo
) {

    public static Builder builder() {
        return new Builder();
    }

    public Builder toBuilder() {
        return new Builder().page(page).limit(limit).status(status).search(search)
                .dateFrom(dateFrom).dateTo(dateTo);
    }

    public Map<String, String> toQueryParams() {
        var map = new LinkedHashMap<String, String>();
        if (page != null) {
            map.put("page", String.valueOf(page));
        }
        if (limit != null) {
            map.put("limit", String.valueOf(limit));
        }
        if (status != null) {
            map.put("status", status);
        }
        if (search != null) {
            map.put("search", search);
        }
        if (dateFrom != null) {
            map.put("date_from", dateFrom);
        }
        if (dateTo != null) {
            map.put("date_to", dateTo);
        }
        return map;
    }

    public static final class Builder {
        private Integer page;
        private Integer limit;
        private String status;
        private String search;
        private String dateFrom;
        private String dateTo;

        public Builder page(Integer page) {
            this.page = page;
            return this;
        }

        public Builder limit(Integer limit) {
            this.limit = limit;
            return this;
        }

        public Builder status(String status) {
            this.status = status;
            return this;
        }

        public Builder search(String search) {
            this.search = search;
            return this;
        }

        public Builder dateFrom(String dateFrom) {
            this.dateFrom = dateFrom;
            return this;
        }

        public Builder dateTo(String dateTo) {
            this.dateTo = dateTo;
            return this;
        }

        public TransactionListParams build() {
            return new TransactionListParams(page, limit, status, search, dateFrom, dateTo);
        }
    }
}
