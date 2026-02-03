package com.missaperto.integration.osm;

import java.util.List;

public class OverpassResponse {
  private List<OverpassElement> elements;

  public List<OverpassElement> getElements() {
    return elements;
  }

  public void setElements(List<OverpassElement> elements) {
    this.elements = elements;
  }
}
