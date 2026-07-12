package cash.asher.param;

import java.util.LinkedHashMap;
import java.util.Map;

/** Query parameters for {@code Invoices.list} / {@code listAutoPaging}. */
public record InvoiceListParams(Integer page, Integer limit, String status) {

    public static Builder builder() {
        return new Builder();
    }

    public Builder toBuilder() {
        return new Builder().page(page).limit(limit).status(status);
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
        return map;
    }

    public static final class Builder {
        private Integer page;
        private Integer limit;
        private String status;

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

        public InvoiceListParams build() {
            return new InvoiceListParams(page, limit, status);
        }
    }
}
