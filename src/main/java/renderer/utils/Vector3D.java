package renderer.utils;

import java.util.Objects;

/**
 * 3D Vector class with comprehensive mathematical operations for 3D graphics.
 * Provides vector arithmetic, geometric operations, and utility functions.
 * 
 * @author 3D Renderer Team
 * @version 1.0
 */
public class Vector3D {
    public final double x, y, z;
    
    // Predefined vectors
    public static final Vector3D ZERO = new Vector3D(0, 0, 0);
    public static final Vector3D ONE = new Vector3D(1, 1, 1);
    public static final Vector3D UP = new Vector3D(0, 1, 0);
    public static final Vector3D DOWN = new Vector3D(0, -1, 0);
    public static final Vector3D LEFT = new Vector3D(-1, 0, 0);
    public static final Vector3D RIGHT = new Vector3D(1, 0, 0);
    public static final Vector3D FORWARD = new Vector3D(0, 0, -1);
    public static final Vector3D BACKWARD = new Vector3D(0, 0, 1);
    
    /**
     * Creates a new 3D vector with the specified components.
     * 
     * @param x The x component
     * @param y The y component
     * @param z The z component
     */
    public Vector3D(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }
    
    /**
     * Creates a vector from an array of components.
     * 
     * @param components Array of [x, y, z] components
     * @throws IllegalArgumentException if array length is not 3
     */
    public Vector3D(double[] components) {
        if (components.length != 3) {
            throw new IllegalArgumentException("Vector3D requires exactly 3 components");
        }
        this.x = components[0];
        this.y = components[1];
        this.z = components[2];
    }
    
    // Basic arithmetic operations
    
    /**
     * Vector addition: this + other
     * 
     * @param other The vector to add
     * @return A new vector representing the sum
     */
    public Vector3D add(Vector3D other) {
        return new Vector3D(x + other.x, y + other.y, z + other.z);
    }
    
    /**
     * Vector subtraction: this - other
     * 
     * @param other The vector to subtract
     * @return A new vector representing the difference
     */
    public Vector3D subtract(Vector3D other) {
        return new Vector3D(x - other.x, y - other.y, z - other.z);
    }
    
    /**
     * Scalar multiplication: this * scalar
     * 
     * @param scalar The scalar to multiply by
     * @return A new vector with scaled components
     */
    public Vector3D multiply(double scalar) {
        return new Vector3D(x * scalar, y * scalar, z * scalar);
    }
    
    /**
     * Component-wise multiplication: this * other
     * 
     * @param other The vector to multiply with
     * @return A new vector with component-wise product
     */
    public Vector3D multiply(Vector3D other) {
        return new Vector3D(x * other.x, y * other.y, z * other.z);
    }
    
    /**
     * Scalar division: this / scalar
     * 
     * @param scalar The scalar to divide by
     * @return A new vector with scaled components
     * @throws ArithmeticException if scalar is zero
     */
    public Vector3D divide(double scalar) {
        if (scalar == 0) {
            throw new ArithmeticException("Division by zero");
        }
        return new Vector3D(x / scalar, y / scalar, z / scalar);
    }
    
    /**
     * Component-wise division: this / other
     * 
     * @param other The vector to divide by
     * @return A new vector with component-wise quotient
     * @throws ArithmeticException if any component of other is zero
     */
    public Vector3D divide(Vector3D other) {
        if (other.x == 0 || other.y == 0 || other.z == 0) {
            throw new ArithmeticException("Division by zero");
        }
        return new Vector3D(x / other.x, y / other.y, z / other.z);
    }
    
    // Geometric operations
    
    /**
     * Dot product: this · other
     * 
     * @param other The vector to dot with
     * @return The dot product as a scalar
     */
    public double dot(Vector3D other) {
        return x * other.x + y * other.y + z * other.z;
    }
    
    /**
     * Cross product: this × other
     * 
     * @param other The vector to cross with
     * @return A new vector perpendicular to both this and other
     */
    public Vector3D cross(Vector3D other) {
        return new Vector3D(
            y * other.z - z * other.y,
            z * other.x - x * other.z,
            x * other.y - y * other.x
        );
    }
    
    /**
     * Vector magnitude (length)
     * 
     * @return The magnitude of the vector
     */
    public double magnitude() {
        return Math.sqrt(x * x + y * y + z * z);
    }
    
    /**
     * Squared magnitude (faster than magnitude for comparisons)
     * 
     * @return The squared magnitude of the vector
     */
    public double magnitudeSquared() {
        return x * x + y * y + z * z;
    }
    
    /**
     * Normalize the vector (make it unit length)
     * 
     * @return A new unit vector in the same direction
     * @throws ArithmeticException if the vector is zero
     */
    public Vector3D normalize() {
        double mag = magnitude();
        if (mag == 0) {
            throw new ArithmeticException("Cannot normalize zero vector");
        }
        return new Vector3D(x / mag, y / mag, z / mag);
    }
    
    /**
     * Safe normalization that returns zero vector if magnitude is zero
     * 
     * @return A normalized vector or zero vector if magnitude is zero
     */
    public Vector3D normalizeSafe() {
        double mag = magnitude();
        if (mag == 0) {
            return ZERO;
        }
        return new Vector3D(x / mag, y / mag, z / mag);
    }
    
    /**
     * Distance to another vector
     * 
     * @param other The other vector
     * @return The distance between this and other
     */
    public double distanceTo(Vector3D other) {
        return subtract(other).magnitude();
    }
    
    /**
     * Squared distance to another vector (faster for comparisons)
     * 
     * @param other The other vector
     * @return The squared distance between this and other
     */
    public double distanceSquaredTo(Vector3D other) {
        return subtract(other).magnitudeSquared();
    }
    
    /**
     * Linear interpolation between this and another vector
     * 
     * @param other The other vector
     * @param t Interpolation factor (0.0 = this, 1.0 = other)
     * @return Interpolated vector
     */
    public Vector3D lerp(Vector3D other, double t) {
        return new Vector3D(
            x + (other.x - x) * t,
            y + (other.y - y) * t,
            z + (other.z - z) * t
        );
    }
    
    /**
     * Spherical linear interpolation (SLERP) for smooth rotation
     * 
     * @param other The other vector
     * @param t Interpolation factor
     * @return Interpolated unit vector
     */
    public Vector3D slerp(Vector3D other, double t) {
        double dot = Math.max(-1.0, Math.min(1.0, this.dot(other)));
        double theta = Math.acos(dot);
        
        if (theta < 1e-6) {
            return lerp(other, t);
        }
        
        double sinTheta = Math.sin(theta);
        double w1 = Math.sin((1 - t) * theta) / sinTheta;
        double w2 = Math.sin(t * theta) / sinTheta;
        
        return multiply(w1).add(other.multiply(w2)).normalize();
    }
    
    // Utility operations
    
    /**
     * Component-wise absolute value
     * 
     * @return Vector with absolute values of components
     */
    public Vector3D abs() {
        return new Vector3D(Math.abs(x), Math.abs(y), Math.abs(z));
    }
    
    /**
     * Component-wise minimum with another vector
     * 
     * @param other The other vector
     * @return Vector with minimum components
     */
    public Vector3D min(Vector3D other) {
        return new Vector3D(
            Math.min(x, other.x),
            Math.min(y, other.y),
            Math.min(z, other.z)
        );
    }
    
    /**
     * Component-wise maximum with another vector
     * 
     * @param other The other vector
     * @return Vector with maximum components
     */
    public Vector3D max(Vector3D other) {
        return new Vector3D(
            Math.max(x, other.x),
            Math.max(y, other.y),
            Math.max(z, other.z)
        );
    }
    
    /**
     * Clamp vector components to a range
     * 
     * @param min Minimum value
     * @param max Maximum value
     * @return Clamped vector
     */
    public Vector3D clamp(double min, double max) {
        return new Vector3D(
            Math.max(min, Math.min(max, x)),
            Math.max(min, Math.min(max, y)),
            Math.max(min, Math.min(max, z))
        );
    }
    
    /**
     * Reflect vector around a normal
     * 
     * @param normal The normal vector (should be unit length)
     * @return Reflected vector
     */
    public Vector3D reflect(Vector3D normal) {
        return subtract(normal.multiply(2 * dot(normal)));
    }
    
    /**
     * Refract vector through a surface
     * 
     * @param normal The surface normal (should be unit length)
     * @param ior The index of refraction ratio
     * @return Refracted vector or zero vector if total internal reflection
     */
    public Vector3D refract(Vector3D normal, double ior) {
        double cosI = -dot(normal);
        double sinT2 = ior * ior * (1.0 - cosI * cosI);
        
        if (sinT2 > 1.0) {
            return ZERO; // Total internal reflection
        }
        
        double cosT = Math.sqrt(1.0 - sinT2);
        return multiply(ior).add(normal.multiply(ior * cosI - cosT));
    }
    
    // Factory methods
    
    /**
     * Create a random unit vector
     * 
     * @return A random unit vector
     */
    public static Vector3D randomUnit() {
        double theta = Math.random() * 2 * Math.PI;
        double phi = Math.acos(2 * Math.random() - 1);
        double x = Math.sin(phi) * Math.cos(theta);
        double y = Math.sin(phi) * Math.sin(theta);
        double z = Math.cos(phi);
        return new Vector3D(x, y, z);
    }
    
    /**
     * Create a random vector in a sphere
     * 
     * @param radius The sphere radius
     * @return A random vector within the sphere
     */
    public static Vector3D randomInSphere(double radius) {
        return randomUnit().multiply(radius * Math.cbrt(Math.random()));
    }
    
    /**
     * Create a random vector on a sphere surface
     * 
     * @param radius The sphere radius
     * @return A random vector on the sphere surface
     */
    public static Vector3D randomOnSphere(double radius) {
        return randomUnit().multiply(radius);
    }
    
    // Object methods
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Vector3D other = (Vector3D) obj;
        return Double.compare(other.x, x) == 0 &&
               Double.compare(other.y, y) == 0 &&
               Double.compare(other.z, z) == 0;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(x, y, z);
    }
    
    @Override
    public String toString() {
        return String.format("Vector3D(%.3f, %.3f, %.3f)", x, y, z);
    }
    
    /**
     * Convert to array representation
     * 
     * @return Array [x, y, z]
     */
    public double[] toArray() {
        return new double[]{x, y, z};
    }
} 