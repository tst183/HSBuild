package example.common;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class Greeting {
    private final String name;

    public String message() {
        return "Hello, " + name + "!";
    }
}
