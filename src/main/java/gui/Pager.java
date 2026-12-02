package gui;

import utils.paging.Pageable;

/**
 * Keeps the current page of a paged table and builds its "Pagina x din y" label.
 */
public class Pager {

    private final int pageSize;

    private int pageNumber;

    private int totalPages = 1;

    /**
     * Creates a pager on the first page.
     *
     * @param pageSize the number of rows on a page
     */
    public Pager(int pageSize) {
        this.pageSize = pageSize;
    }

    public int getPageSize() {
        return pageSize;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public void reset() {
        pageNumber = 0;
        totalPages = 1;
    }

    /**
     * Stores the total number of rows and moves back to the last page if the current one no longer exists.
     *
     * @param totalElements the number of rows in all pages
     * @return true when the page number changed and the page must be read again
     */
    public boolean update(int totalElements) {
        totalPages = Math.max(1, new Pageable(0, pageSize).getTotalPages(totalElements));

        if (pageNumber >= totalPages) {
            pageNumber = totalPages - 1;

            return true;
        }

        return false;
    }

    public boolean hasPrevious() {
        return pageNumber > 0;
    }

    public boolean hasNext() {
        return pageNumber + 1 < totalPages;
    }

    public void previous() {
        if (hasPrevious()) {
            pageNumber--;
        }
    }

    public void next() {
        if (hasNext()) {
            pageNumber++;
        }
    }

    public String getLabel() {
        return "Pagina " + (pageNumber + 1) + " din " + totalPages;
    }
}
