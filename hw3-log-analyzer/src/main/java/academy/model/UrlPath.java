package academy.model;

public final class UrlPath extends PathOrUrl {
    private final String url;

    public UrlPath(String url) {
        this.url = url;
    }

    @Override
    public String toString() {
        return url;
    }
}
