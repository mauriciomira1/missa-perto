package com.missaperto.parish;

import com.missaperto.schedule.ScheduleResponse;
import java.util.List;
import java.util.UUID;

public class ParishDetailResponse {
  private UUID id;
  private String name;
  private String city;
  private String state;
  private String addressLine;
  private double lat;
  private double lng;
  private String phone;
  private String website;
  private List<ScheduleResponse> schedules;

  public ParishDetailResponse(
      UUID id,
      String name,
      String city,
      String state,
      String addressLine,
      double lat,
      double lng,
      String phone,
      String website,
      List<ScheduleResponse> schedules) {
    this.id = id;
    this.name = name;
    this.city = city;
    this.state = state;
    this.addressLine = addressLine;
    this.lat = lat;
    this.lng = lng;
    this.phone = phone;
    this.website = website;
    this.schedules = schedules;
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

  public List<ScheduleResponse> getSchedules() {
    return schedules;
  }
}
