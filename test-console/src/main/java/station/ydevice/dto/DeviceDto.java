package station.ydevice.dto;

import java.util.List;

public record DeviceDto(String status, List<Devices> devices) {
}

