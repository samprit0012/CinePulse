package com.cinepulse.model;

public interface Streamable {
    String getStreamUrl();
    StreamQuality getMaxAvailableQuality();
    String playPreview();
}
