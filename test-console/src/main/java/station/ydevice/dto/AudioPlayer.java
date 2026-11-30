package station.ydevice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AudioPlayer(@JsonProperty("music_quality") String musicQuality) {
}
