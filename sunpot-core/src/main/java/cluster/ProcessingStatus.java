package cluster;

public enum ProcessingStatus {
    NEW(0),
    FAILED(1),
    PROCESSING(2),
    DONE(3),
    EMPTY(4);

    private final int statusCode;

    ProcessingStatus(final int status) {
        this.statusCode = status;
    }

    public int statusCode() {
        return statusCode;
    }

    /**
     * Initialize a {@link ProcessingStatus} from a status Code.
     *
     * @param statusCode 0 = NEW, 1 = FAILED, 2 = PROCESSING, 3 = DONE, 4 = EMPTY
     * @return
     * @throws {@Link IllegalArgumentException}
     */
    public static ProcessingStatus fromStatusCode(int statusCode) {
        for (ProcessingStatus p : values()) {
            if (p.statusCode() == statusCode) return p;
        }
        throw new IllegalArgumentException("Wrong statusCode of: " + statusCode);
    }
}
