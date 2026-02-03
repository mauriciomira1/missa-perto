package com.missaperto.integration.osm;

import java.util.List;

public class NominatimSearchResult {
  private String lat;
  private String lon;
  private List<String> boundingbox;

  public String getLat() {
    return lat;
  }

  public void setLat(String lat) {
    this.lat = lat;
  }

  public String getLon() {
    return lon;
  }

  public void setLon(String lon) {
    this.lon = lon;
  }

  public List<String> getBoundingbox() {
    return boundingbox;
  }

  public void setBoundingbox(List<String> boundingbox) {
    this.boundingbox = boundingbox;
  }
}
