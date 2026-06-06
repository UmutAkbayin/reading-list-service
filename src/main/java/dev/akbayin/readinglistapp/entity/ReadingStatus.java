package dev.akbayin.readinglistapp.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum ReadingStatus {
    WANT_TO_READ("want to read"),
    CURRENTLY_READING("currently reading"),
    DID_NOT_FINISH("did not finish"),
    READ("read");

    @JsonValue
    private final String label;

    @JsonCreator
    public static ReadingStatus fromLabel(String label) {
        return Arrays.stream(values())
            .filter(s -> s.label.equals(label))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Unknown reading status: " + label));
    }
}
