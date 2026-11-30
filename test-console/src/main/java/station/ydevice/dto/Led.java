package station.ydevice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Led(@JsonProperty("time_visualization") TimeVisualization timeVisualization) {
}
