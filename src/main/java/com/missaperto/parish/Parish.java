package com.missaperto.parish;

import com.missaperto.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "parishes")
public class Parish extends BaseEntity {

  @Id
  private UUID id;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false)
  private String city;

  @Column(nullable = false, length = 2)
  private String state;

  @Column(name = "address_line", nullable = false)
  private String addressLine;

  @Column(nullable = false)
  private double lat;

  @Column(nullable = false)
  private double lng;

  @Column(name = "osm_type", nullable = false)
  private String osmType;

  @Column(name = "osm_id", nullable = false)
  private long osmId;

  private String phone;

  private String website;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private ParishStatus status;

  @Column(name = "claimed_by_user_id")
  private UUID claimedByUserId;

  public Parish() {}

  public Parish(
      UUID id,
      String name,
      String city,
      String state,
      String addressLine,
      double lat,
      double lng,
      String osmType,
      long osmId,
      String phone,
      String website,
      ParishStatus status,
      UUID claimedByUserId) {
    this.id = id;
    this.name = name;
    this.city = city;
    this.state = state;
    this.addressLine = addressLine;
    this.lat = lat;
    this.lng = lng;
    this.osmType = osmType;
    this.osmId = osmId;
    this.phone = phone;
    this.website = website;
    this.status = status;
    this.claimedByUserId = claimedByUserId;
  }

  public UUID getId() {
    return id;
  }

  public void setId(UUID id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getCity() {
    return city;
  }

  public void setCity(String city) {
    this.city = city;
  }

  public String getState() {
    return state;
  }

  public void setState(String state) {
    this.state = state;
  }

  public String getAddressLine() {
    return addressLine;
  }

  public void setAddressLine(String addressLine) {
    this.addressLine = addressLine;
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

  public ParishStatus getStatus() {
    return status;
  }

  public void setStatus(ParishStatus status) {
    this.status = status;
  }

  public UUID getClaimedByUserId() {
    return claimedByUserId;
  }

  public void setClaimedByUserId(UUID claimedByUserId) {
    this.claimedByUserId = claimedByUserId;
  }
}
