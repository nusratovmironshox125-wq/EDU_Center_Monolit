package uz.educenter.info.time.service;

import uz.educenter.info.time.dto.CurrentTimeResponse;

public interface TimeService {

    /** Current time of the configured zone, taken from the external time server when it is reachable. */
    CurrentTimeResponse now();
}
