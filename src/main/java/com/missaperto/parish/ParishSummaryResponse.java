package com.missaperto.parish;

import java.util.UUID;

public class ParishSummaryResponse {
  private UUID id;
  private String name;
  private String city;
  private String state;
  private String addressLine;
  private double lat;
  private double lng;
  private String phone;
  private String website;

  public ParishSummaryResponse(
      UUID id,
      String name,
      String city,
      String state,
      String addressLine,
      double lat,
      double lng,
      String phone,
      String website) {
    this.id = id;
    this.name = name;
    this.city = city;
    this.state = state;
    this.addressLine = addressLine;
    this.lat = lat;
    this.lng = lng;
    this.phone = phone;
    this.website = website;
  }

  public UUID getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getCity() {
    return city;
  }

  public String getState() {
    return state;
  }

  public String getAddressLine() {
    return addressLine;
  }

  public double getLat() {
    return lat;
  }

  public double getLng() {
    return lng;
  }

  public String getPhone() {
    return phone;
  }

  public String getWebsite() {
    return website;
  }
}
