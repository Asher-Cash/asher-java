package cash.asher.param;

import java.util.LinkedHashMap;
import java.util.Map;

/** Query parameters for {@code PaymentLinks.list} / {@code listAutoPaging}. */
public record PaymentLinkListParams(Integer page, Integer limit) {

    public static Builder builder() {
        return new Builder();
    }

    public Builder toBuilder() {
        return new Builder().page(page).limit(limit);
    }

    public Map<String, String> toQueryParams() {
        var map = new LinkedHashMap<String, String>();
        if (page != null) {
            map.put("page", String.valueOf(page));
        }
        if (limit != null) {
            map.put("limit", String.valueOf(limit));
        }
        return map;
    }

    public static final class Builder {
        private Integer page;
        private Integer limit;

        public Builder page(Integer page) {
            this.page = page;
            return this;
        }

        public Builder limit(Integer limit) {
            this.limit = limit;
            return this;
        }

        public PaymentLinkListParams build() {
            return new PaymentLinkListParams(page, limit);
        }
    }
}
