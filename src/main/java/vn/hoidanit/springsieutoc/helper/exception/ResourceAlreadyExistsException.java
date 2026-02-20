package vn.hoidanit.springsieutoc.helper.exception;

public class ResourceAlreadyExistsException extends RuntimeException {
    // viet rieng exception de giam thieu su phu thuoc vao thu vien, hoac ben thu 3
    private static final long serialVersionUID = 1L;

    public ResourceAlreadyExistsException(String message) {
        super(message);
    }
}
