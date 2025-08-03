package renderer.geometry;

import renderer.core.Intersection;
import renderer.core.Ray;
import renderer.materials.Material;
import renderer.utils.Matrix4x4;
import renderer.utils.Vector3D;

/**
 * Sphere shape implementation.
 * Provides efficient ray-sphere intersection testing and geometric calculations.
 * 
 * @author 3D Renderer Team
 * @version 1.0
 */
public class Sphere implements Shape {
    private Vector3D center;
    private double radius;
    private Material material;
    private Matrix4x4 transform;
    private Matrix4x4 inverseTransform;
    private Matrix4x4 inverseTransposeTransform;
    private String name;
    
    /**
     * Creates a sphere with default properties.
     * 
     * @param center The center point
     * @param radius The radius
     * @param material The material
     */
    public Sphere(Vector3D center, double radius, Material material) {
        this(center, radius, material, Matrix4x4.IDENTITY, "Sphere");
    }
    
    /**
     * Creates a sphere with custom properties.
     * 
     * @param center The center point
     * @param radius The radius
     * @param material The material
     * @param transform The transformation matrix
     * @param name The shape name
     */
    public Sphere(Vector3D center, double radius, Material material, Matrix4x4 transform, String name) {
        this.center = center;
        this.radius = Math.abs(radius);
        this.material = material;
        this.transform = transform;
        this.inverseTransform = transform.inverse();
        this.inverseTransposeTransform = inverseTransform.transpose();
        this.name = name;
    }
    
    @Override
    public Intersection intersect(Ray ray) {
        return intersect(ray, 0.001, Double.POSITIVE_INFINITY);
    }
    
    @Override
    public Intersection intersect(Ray ray, double minDistance, double maxDistance) {
        // Transform ray to local space
        Ray localRay = ray.transform(inverseTransform);
        
        Vector3D localCenter = inverseTransform.transformPoint(center);
        Vector3D localOrigin = localRay.getOrigin();
        Vector3D localDirection = localRay.getDirection();
        
        // Vector from ray origin to sphere center
        Vector3D oc = localOrigin.subtract(localCenter);
        
        // Coefficients of quadratic equation
        double a = localDirection.dot(localDirection);
        double b = 2.0 * oc.dot(localDirection);
        double c = oc.dot(oc) - radius * radius;
        
        // Discriminant
        double discriminant = b * b - 4 * a * c;
        
        if (discriminant < 0) {
            return null; // No intersection
        }
        
        // Find the closest intersection point
        double sqrtDiscriminant = Math.sqrt(discriminant);
        double t1 = (-b - sqrtDiscriminant) / (2.0 * a);
        double t2 = (-b + sqrtDiscriminant) / (2.0 * a);
        
        // Check if intersections are within range
        double t = -1;
        if (t1 >= minDistance && t1 <= maxDistance) {
            t = t1;
        } else if (t2 >= minDistance && t2 <= maxDistance) {
            t = t2;
        } else {
            return null; // No intersection in range
        }
        
        // Calculate intersection point in local space
        Vector3D localPoint = localRay.pointAt(t);
        
        // Transform back to world space
        Vector3D worldPoint = transform.transformPoint(localPoint);
        
        // Calculate normal in local space
        Vector3D localNormal = localPoint.subtract(localCenter).normalize();
        
        // Transform normal to world space
        Vector3D worldNormal = inverseTransposeTransform.transformVector(localNormal).normalize();
        
        // Calculate texture coordinates
        double[] uv = calculateTextureCoordinates(localPoint);
        
        return new Intersection(worldPoint, worldNormal, t, material, uv[0], uv[1]);
    }
    
    @Override
    public Material getMaterial() {
        return material;
    }
    
    @Override
    public void setMaterial(Material material) {
        this.material = material;
    }
    
    @Override
    public Matrix4x4 getTransform() {
        return transform;
    }
    
    @Override
    public void setTransform(Matrix4x4 transform) {
        this.transform = transform;
        this.inverseTransform = transform.inverse();
        this.inverseTransposeTransform = inverseTransform.transpose();
    }
    
    @Override
    public Matrix4x4 getInverseTransform() {
        return inverseTransform;
    }
    
    @Override
    public Matrix4x4 getInverseTransposeTransform() {
        return inverseTransposeTransform;
    }
    
    @Override
    public double[] getBoundingBox() {
        // Transform the sphere's bounding box
        Vector3D min = center.subtract(new Vector3D(radius, radius, radius));
        Vector3D max = center.add(new Vector3D(radius, radius, radius));
        
        // Transform the corners of the bounding box
        Vector3D[] corners = {
            transform.transformPoint(new Vector3D(min.x, min.y, min.z)),
            transform.transformPoint(new Vector3D(min.x, min.y, max.z)),
            transform.transformPoint(new Vector3D(min.x, max.y, min.z)),
            transform.transformPoint(new Vector3D(min.x, max.y, max.z)),
            transform.transformPoint(new Vector3D(max.x, min.y, min.z)),
            transform.transformPoint(new Vector3D(max.x, min.y, max.z)),
            transform.transformPoint(new Vector3D(max.x, max.y, min.z)),
            transform.transformPoint(new Vector3D(max.x, max.y, max.z))
        };
        
        // Find the minimum and maximum coordinates
        double minX = Double.POSITIVE_INFINITY, minY = Double.POSITIVE_INFINITY, minZ = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY, maxY = Double.NEGATIVE_INFINITY, maxZ = Double.NEGATIVE_INFINITY;
        
        for (Vector3D corner : corners) {
            minX = Math.min(minX, corner.x);
            minY = Math.min(minY, corner.y);
            minZ = Math.min(minZ, corner.z);
            maxX = Math.max(maxX, corner.x);
            maxY = Math.max(maxY, corner.y);
            maxZ = Math.max(maxZ, corner.z);
        }
        
        return new double[]{minX, minY, minZ, maxX, maxY, maxZ};
    }
    
    @Override
    public Vector3D getCenter() {
        return transform.transformPoint(center);
    }
    
    @Override
    public double getSurfaceArea() {
        return 4.0 * Math.PI * radius * radius;
    }
    
    @Override
    public double getVolume() {
        return (4.0 / 3.0) * Math.PI * radius * radius * radius;
    }
    
    @Override
    public boolean contains(Vector3D point) {
        Vector3D localPoint = inverseTransform.transformPoint(point);
        Vector3D localCenter = inverseTransform.transformPoint(center);
        return localPoint.distanceSquaredTo(localCenter) <= radius * radius;
    }
    
    @Override
    public Vector3D getNormal(Vector3D point) {
        Vector3D localPoint = inverseTransform.transformPoint(point);
        Vector3D localCenter = inverseTransform.transformPoint(center);
        Vector3D localNormal = localPoint.subtract(localCenter).normalize();
        return inverseTransposeTransform.transformVector(localNormal).normalize();
    }
    
    @Override
    public Vector3D getClosestPoint(Vector3D point) {
        Vector3D localPoint = inverseTransform.transformPoint(point);
        Vector3D localCenter = inverseTransform.transformPoint(center);
        Vector3D direction = localPoint.subtract(localCenter);
        
        if (direction.magnitudeSquared() <= radius * radius) {
            // Point is inside or on the sphere
            return point;
        }
        
        // Point is outside the sphere
        Vector3D localClosest = localCenter.add(direction.normalize().multiply(radius));
        return transform.transformPoint(localClosest);
    }
    
    @Override
    public double[] getTextureCoordinates(Vector3D point) {
        Vector3D localPoint = inverseTransform.transformPoint(point);
        Vector3D localCenter = inverseTransform.transformPoint(center);
        Vector3D direction = localPoint.subtract(localCenter).normalize();
        
        // Convert to spherical coordinates
        double u = 0.5 + Math.atan2(direction.z, direction.x) / (2.0 * Math.PI);
        double v = 0.5 - Math.asin(direction.y) / Math.PI;
        
        return new double[]{u, v};
    }
    
    /**
     * Calculates texture coordinates for a point in local space.
     * 
     * @param localPoint The point in local space
     * @return Texture coordinates [u, v]
     */
    private double[] calculateTextureCoordinates(Vector3D localPoint) {
        Vector3D localCenter = inverseTransform.transformPoint(center);
        Vector3D direction = localPoint.subtract(localCenter).normalize();
        
        // Convert to spherical coordinates
        double u = 0.5 + Math.atan2(direction.z, direction.x) / (2.0 * Math.PI);
        double v = 0.5 - Math.asin(direction.y) / Math.PI;
        
        return new double[]{u, v};
    }
    
    @Override
    public String getName() {
        return name;
    }
    
    @Override
    public void setName(String name) {
        this.name = name;
    }
    
    @Override
    public Shape copy() {
        return new Sphere(center, radius, material, transform, name);
    }
    
    @Override
    public boolean isEmissive() {
        return material.isEmissive();
    }
    
    @Override
    public boolean isTransparent() {
        return material.isTransparent();
    }
    
    @Override
    public boolean isReflective() {
        return material.isReflective();
    }
    
    /**
     * Gets the radius of the sphere.
     * 
     * @return The radius
     */
    public double getRadius() {
        return radius;
    }
    
    /**
     * Sets the center position of the sphere.
     * 
     * @param position The new center position
     */
    public void setPosition(Vector3D position) {
        this.center = position;
    }
    
    /**
     * Sets the radius of the sphere.
     * 
     * @param radius The new radius
     */
    public void setRadius(double radius) {
        this.radius = Math.abs(radius);
    }
    
    @Override
    public String toString() {
        return String.format("Sphere(name=%s, center=%s, radius=%.2f, material=%s)",
                           name, center, radius, material.getName());
    }
} 