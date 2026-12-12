package com.cinepulse.model;

public interface Downloadable {
    double getDownloadSizeMb();
    String prepareOfflinePackage(StreamQuality quality);
}
