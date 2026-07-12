package cash.asher.param;

import java.util.LinkedHashMap;
import java.util.Map;

/** Query parameters for {@code Customers.list} / {@code listAutoPaging}. */
public record CustomerListParams(Integer page, Integer limit, String search) {

    public static Builder builder() {
        return new Builder();
    }

    public Builder toBuilder() {
        return new Builder().page(page).limit(limit).search(search);
    }

    public Map<String, String> toQueryParams() {
        var map = new LinkedHashMap<String, String>();
        if (page != null) {
            map.put("page", String.valueOf(page));
        }
        if (limit != null) {
            map.put("limit", String.valueOf(limit));
        }
        if (search != null) {
            map.put("search", search);
        }
        return map;
    }

    public static final class Builder {
        private Integer page;
        private Integer limit;
        private String search;

        public Builder page(Integer page) {
            this.page = page;
            return this;
        }

        public Builder limit(Integer limit) {
            this.limit = limit;
            return this;
        }

        public Builder search(String search) {
            this.search = search;
            return this;
        }

        public CustomerListParams build() {
            return new CustomerListParams(page, limit, search);
        }
    }
}
