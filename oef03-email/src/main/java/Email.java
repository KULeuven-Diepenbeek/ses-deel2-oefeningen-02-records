public record Email(String address) {
    public Email {
        if (address == null)
            throw new NullPointerException();
        if (!address.endsWith(".com") &&
            !address.endsWith(".be"))
            throw new IllegalArgumentException();
        if (!address.contains("@"))
            throw new IllegalArgumentException();
        if (address.indexOf('@') != address.lastIndexOf('@'))
            throw new IllegalArgumentException();
    }
}
