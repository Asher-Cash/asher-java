package cash.asher.model;

import java.util.List;

/**
 * One page of results from a list endpoint.
 *
 * @param data  the items on this page
 * @param total the grand total matching the query across all pages, not just this one
 * @param <T>   the resource type
 */
public record ListResult<T>(List<T> data, int total) {
}
