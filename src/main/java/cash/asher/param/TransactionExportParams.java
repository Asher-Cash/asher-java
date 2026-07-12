package cash.asher.param;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Query parameters for {@code Transactions.export}. Same filters as {@link
 * TransactionListParams} minus pagination — export returns everything matching.
 *
 * @param status   exact-match status filter, nullable
 * @param search   free-text search against tx hash / customer / etc., nullable
 * @param dateFrom ISO date string ({@code YYYY-MM-DD}), nullable
 * @param dateTo   ISO date string ({@code YYYY-MM-DD}), nullable
 */
public record TransactionExportParams(String status, String search, String dateFrom, String dateTo) {

    public static Builder builder() {
        return new Builder();
    }

    public Map<String, String> toQueryParams() {
        var map = new LinkedHashMap<String, String>();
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
        private String status;
        private String search;
        private String dateFrom;
        private String dateTo;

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

        public TransactionExportParams build() {
            return new TransactionExportParams(status, search, dateFrom, dateTo);
        }
    }
}
