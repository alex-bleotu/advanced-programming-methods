package utils.paging;

import java.util.List;

public class Page<E> {

    private final List<E> elementsOnPage;

    private final int totalNumberOfElements;

    /**
     * Creates a page.
     *
     * @param elementsOnPage the elements of this page
     * @param totalNumberOfElements the number of elements in all pages
     */
    public Page(List<E> elementsOnPage, int totalNumberOfElements) {
        this.elementsOnPage = elementsOnPage;
        this.totalNumberOfElements = totalNumberOfElements;
    }

    public List<E> getElementsOnPage() {
        return elementsOnPage;
    }

    public int getTotalNumberOfElements() {
        return totalNumberOfElements;
    }
}
