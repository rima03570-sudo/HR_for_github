package com.company.model;

/**
 * A surveillance camera. Adds a camera type (e.g. Dome) and a resolution.
 */
public class Camera extends Equipment {
    private String type;
    private String resolution;

    /**
     * Creates a camera.
     *
     * @param name       the item name
     * @param qty        the quantity in stock
     * @param price      the unit price
     * @param type       the camera type, e.g. Dome or Bullet
     * @param resolution the resolution, e.g. 4MP
     */
    public Camera(String name, int qty, double price,
                  String type, String resolution) {
        super(name, qty, price);
        setType(type);
        setResolution(resolution);
    }

    @Override
    public String getCategory() { return "Camera"; }

    @Override
    public String getType() { return type; }

    @Override
    public String getExtraInfo() { return resolution; }

    /** @param type the new type; null is stored as empty text */
    public void setType(String type) { this.type = type == null ? "" : type.trim(); }

    /** @return the resolution */
    public String getResolution() { return resolution; }

    /** @param resolution the new resolution; null is stored as empty text */
    public void setResolution(String resolution) {
        this.resolution = resolution == null ? "" : resolution.trim();
    }

    @Override
    public String getSummary() {
        return super.getSummary() + " [" + type + ", " + resolution + "]";
    }
}
