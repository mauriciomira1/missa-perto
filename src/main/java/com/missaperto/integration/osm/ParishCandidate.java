package com.missaperto.integration.osm;

public class ParishCandidate {
  private String name;
  private String address;
  private double lat;
  private double lng;
  private String osmType;
  private long osmId;
  private String phone;
  private String website;

  public ParishCandidate() {}

  public ParishCandidate(
      String name,
      String address,
      double lat,
      double lng,
      String osmType,
      long osmId,
      String phone,
      String website) {
    this.name = name;
    this.address = address;
    this.lat = lat;
    this.lng = lng;
    this.osmType = osmType;
    this.osmId = osmId;
    this.phone = phone;
    this.website = website;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getAddress() {
    return address;
  }

  public void setAddress(String address) {
    this.address = address;
  }

  public double getLat() {
    return lat;
  }

  public void setLat(double lat) {
    this.lat = lat;
  }

  public double getLng() {
    return lng;
  }

  public void setLng(double lng) {
    this.lng = lng;
  }

  public String getOsmType() {
    return osmType;
  }

  public void setOsmType(String osmType) {
    this.osmType = osmType;
  }

  public long getOsmId() {
    return osmId;
  }

  public void setOsmId(long osmId) {
    this.osmId = osmId;
  }

  public String getPhone() {
    return phone;
  }

  public void setPhone(String phone) {
    this.phone = phone;
  }

  public String getWebsite() {
    return website;
  }

  public void setWebsite(String website) {
    this.website = website;
  }
}
