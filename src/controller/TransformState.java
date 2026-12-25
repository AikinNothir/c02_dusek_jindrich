package controller;

import transform.Mat4;
import transform.Mat4RotX;
import transform.Mat4RotY;
import transform.Mat4RotZ;
import transform.Mat4Scale;
import transform.Mat4Transl;

public class TransformState {

    // Translation
    private double x, y, z;

    // Rotation in degrees
    private double rotationX, rotationY, rotationZ;

    // Scaling
    private double scaleX, scaleY, scaleZ;

    public TransformState(
            double x, double y, double z,
            double rotationX, double rotationY, double rotationZ,
            double scaleX, double scaleY, double scaleZ
    ) {
        this.x = x;
        this.y = y;
        this.z = z;

        this.rotationX = rotationX;
        this.rotationY = rotationY;
        this.rotationZ = rotationZ;

        this.scaleX = scaleX;
        this.scaleY = scaleY;
        this.scaleZ = scaleZ;
    }

    public Mat4 toMatrix() {
        return new Mat4RotX(Math.toRadians(rotationX))
                .mul(new Mat4RotY(Math.toRadians(rotationY)))
                .mul(new Mat4RotZ(Math.toRadians(rotationZ)))
                .mul(new Mat4Scale(scaleX, scaleY, scaleZ))
                .mul(new Mat4Transl(x, y, z));
    }

    public void setTranslation(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public void setRotation(double x, double y, double z) {
        this.rotationX = x;
        this.rotationY = y;
        this.rotationZ = z;
    }

    public void setScaling(double x, double y, double z) {
        this.scaleX = x;
        this.scaleY = y;
        this.scaleZ = z;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getZ() {
        return z;
    }

    public double getRotationX() {
        return rotationX;
    }

    public double getRotationY() {
        return rotationY;
    }

    public double getRotationZ() {
        return rotationZ;
    }

    public double getScaleX() {
        return scaleX;
    }

    public double getScaleY() {
        return scaleY;
    }

    public double getScaleZ() {
        return scaleZ;
    }
}