package utils.paging;

public class Pageable {

    private final int pageNumber;

    private final int pageSize;

    /**
     * Creates a page request.
     *
     * @param pageNumber the zero-based page number
     * @param pageSize the number of elements on a page
     * @throws IllegalArgumentException if pageNumber is negative or pageSize is not positive
     */
    public Pageable(int pageNumber, int pageSize) {
        if (pageNumber < 0) {
            throw new IllegalArgumentException("The page number must not be negative");
        }

        if (pageSize <= 0) {
            throw new IllegalArgumentException("The page size must be positive");
        }

        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public int getPageSize() {
        return pageSize;
    }

    /**
     * Computes the number of elements skipped before this page.
     *
     * @return pageNumber * pageSize
     */
    public long getOffset() {
        return (long) pageNumber * pageSize;
    }

    /**
     * Computes how many pages are needed for a number of elements.
     *
     * @param totalNumberOfElements the number of elements in all pages
     * @return the number of pages, 0 when there are no elements
     */
    public int getTotalPages(int totalNumberOfElements) {
        return (int) ((totalNumberOfElements + (long) pageSize - 1) / pageSize);
    }
}
