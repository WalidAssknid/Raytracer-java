package renderer.core;

import renderer.utils.Vector3D;
import renderer.materials.Material;

/**
 * Represents the result of a ray-object intersection.
 * Contains all necessary information for rendering including position, normal, material, and distance.
 * 
 * @author 3D Renderer Team
 * @version 1.0
 */
public class Intersection {
    private final Vector3D point;
    private final Vector3D normal;
    private final double distance;
    private final Material material;
    private final Vector3D tangent;
    private final Vector3D bitangent;
    private final double u, v; // Texture coordinates
    
    /**
     * Creates a new intersection with basic information.
     * 
     * @param point The intersection point
     * @param normal The surface normal at the intersection point
     * @param distance The distance from ray origin to intersection
     * @param material The material at the intersection point
     */
    public Intersection(Vector3D point, Vector3D normal, double distance, Material material) {
        this(point, normal, distance, material, Vector3D.ZERO, Vector3D.ZERO, 0, 0);
    }
    
    /**
     * Creates a new intersection with texture coordinates.
     * 
     * @param point The intersection point
     * @param normal The surface normal at the intersection point
     * @param distance The distance from ray origin to intersection
     * @param material The material at the intersection point
     * @param u U texture coordinate
     * @param v V texture coordinate
     */
    public Intersection(Vector3D point, Vector3D normal, double distance, Material material, double u, double v) {
        this(point, normal, distance, material, Vector3D.ZERO, Vector3D.ZERO, u, v);
    }
    
    /**
     * Creates a new intersection with complete information.
     * 
     * @param point The intersection point
     * @param normal The surface normal at the intersection point
     * @param distance The distance from ray origin to intersection
     * @param material The material at the intersection point
     * @param tangent The tangent vector
     * @param bitangent The bitangent vector
     * @param u U texture coordinate
     * @param v V texture coordinate
     */
    public Intersection(Vector3D point, Vector3D normal, double distance, Material material, 
                       Vector3D tangent, Vector3D bitangent, double u, double v) {
        this.point = point;
        this.normal = normal.normalize();
        this.distance = distance;
        this.material = material;
        this.tangent = tangent;
        this.bitangent = bitangent;
        this.u = u;
        this.v = v;
    }
    
    /**
     * Gets the intersection point.
     * 
     * @return The 3D point where the ray intersects the surface
     */
    public Vector3D getPoint() {
        return point;
    }
    
    /**
     * Gets the surface normal at the intersection point.
     * 
     * @return The normalized surface normal
     */
    public Vector3D getNormal() {
        return normal;
    }
    
    /**
     * Gets the distance from ray origin to intersection.
     * 
     * @return The distance along the ray
     */
    public double getDistance() {
        return distance;
    }
    
    /**
     * Gets the material at the intersection point.
     * 
     * @return The material properties
     */
    public Material getMaterial() {
        return material;
    }
    
    /**
     * Gets the tangent vector (for normal mapping).
     * 
     * @return The tangent vector
     */
    public Vector3D getTangent() {
        return tangent;
    }
    
    /**
     * Gets the bitangent vector (for normal mapping).
     * 
     * @return The bitangent vector
     */
    public Vector3D getBitangent() {
        return bitangent;
    }
    
    /**
     * Gets the U texture coordinate.
     * 
     * @return U coordinate (0-1)
     */
    public double getU() {
        return u;
    }
    
    /**
     * Gets the V texture coordinate.
     * 
     * @return V coordinate (0-1)
     */
    public double getV() {
        return v;
    }
    
    /**
     * Creates a new intersection with offset point to prevent self-intersection.
     * 
     * @param offset The offset distance
     * @return New intersection with offset point
     */
    public Intersection offset(double offset) {
        Vector3D offsetPoint = point.add(normal.multiply(offset));
        return new Intersection(offsetPoint, normal, distance, material, tangent, bitangent, u, v);
    }
    
    /**
     * Creates a new intersection with transformed coordinates.
     * 
     * @param transform The transformation matrix
     * @return Transformed intersection
     */
    public Intersection transform(renderer.utils.Matrix4x4 transform) {
        Vector3D newPoint = transform.transformPoint(point);
        Vector3D newNormal = transform.transformNormal(normal);
        Vector3D newTangent = tangent.equals(Vector3D.ZERO) ? Vector3D.ZERO : transform.transformVector(tangent);
        Vector3D newBitangent = bitangent.equals(Vector3D.ZERO) ? Vector3D.ZERO : transform.transformVector(bitangent);
        
        return new Intersection(newPoint, newNormal, distance, material, newTangent, newBitangent, u, v);
    }
    
    /**
     * Checks if this intersection is valid (positive distance).
     * 
     * @return true if the intersection is valid
     */
    public boolean isValid() {
        return distance > 0;
    }
    
    /**
     * Checks if this intersection is closer than another.
     * 
     * @param other The other intersection to compare with
     * @return true if this intersection is closer
     */
    public boolean isCloserThan(Intersection other) {
        return distance < other.distance;
    }
    
    /**
     * Creates a reflected ray from this intersection.
     * 
     * @param ray The incident ray
     * @return A new reflected ray
     */
    public renderer.core.Ray createReflectedRay(renderer.core.Ray ray) {
        return ray.reflect(normal, point);
    }
    
    /**
     * Creates a refracted ray from this intersection.
     * 
     * @param ray The incident ray
     * @param ior The index of refraction ratio
     * @return A new refracted ray, or null if total internal reflection
     */
    public renderer.core.Ray createRefractedRay(renderer.core.Ray ray, double ior) {
        return ray.refract(normal, point, ior);
    }
    
    /**
     * Calculates the view direction from a ray.
     * 
     * @param ray The incident ray
     * @return The view direction (normalized)
     */
    public Vector3D getViewDirection(renderer.core.Ray ray) {
        return ray.getDirection().multiply(-1);
    }
    
    /**
     * Calculates the half vector between view and light directions.
     * 
     * @param viewDirection The view direction
     * @param lightDirection The light direction
     * @return The half vector (normalized)
     */
    public Vector3D getHalfVector(Vector3D viewDirection, Vector3D lightDirection) {
        return viewDirection.add(lightDirection).normalize();
    }
    
    /**
     * Gets the surface tangent space matrix.
     * 
     * @return 3x3 matrix with tangent, bitangent, and normal as columns
     */
    public renderer.utils.Matrix4x4 getTangentSpaceMatrix() {
        if (tangent.equals(Vector3D.ZERO) || bitangent.equals(Vector3D.ZERO)) {
            // Create a default tangent space
            Vector3D up = Math.abs(normal.y) < 0.9 ? Vector3D.UP : Vector3D.RIGHT;
            Vector3D tangent = normal.cross(up).normalize();
            Vector3D bitangent = normal.cross(tangent);
            
            return new renderer.utils.Matrix4x4(new double[][]{
                {tangent.x, bitangent.x, normal.x, 0},
                {tangent.y, bitangent.y, normal.y, 0},
                {tangent.z, bitangent.z, normal.z, 0},
                {0, 0, 0, 1}
            });
        }
        
        return new renderer.utils.Matrix4x4(new double[][]{
            {tangent.x, bitangent.x, normal.x, 0},
            {tangent.y, bitangent.y, normal.y, 0},
            {tangent.z, bitangent.z, normal.z, 0},
            {0, 0, 0, 1}
        });
    }
    
    /**
     * Transforms a vector from world space to tangent space.
     * 
     * @param worldVector The vector in world space
     * @return The vector in tangent space
     */
    public Vector3D worldToTangentSpace(Vector3D worldVector) {
        renderer.utils.Matrix4x4 tbn = getTangentSpaceMatrix();
        return tbn.transformVector(worldVector);
    }
    
    /**
     * Transforms a vector from tangent space to world space.
     * 
     * @param tangentVector The vector in tangent space
     * @return The vector in world space
     */
    public Vector3D tangentToWorldSpace(Vector3D tangentVector) {
        renderer.utils.Matrix4x4 tbn = getTangentSpaceMatrix();
        renderer.utils.Matrix4x4 inverse = tbn.inverse();
        return inverse.transformVector(tangentVector);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Intersection other = (Intersection) obj;
        return point.equals(other.point) &&
               normal.equals(other.normal) &&
               Double.compare(other.distance, distance) == 0 &&
               material.equals(other.material) &&
               Double.compare(other.u, u) == 0 &&
               Double.compare(other.v, v) == 0;
    }
    
    @Override
    public int hashCode() {
        int result = point.hashCode();
        result = 31 * result + normal.hashCode();
        result = 31 * result + Double.hashCode(distance);
        result = 31 * result + material.hashCode();
        result = 31 * result + Double.hashCode(u);
        result = 31 * result + Double.hashCode(v);
        return result;
    }
    
    @Override
    public String toString() {
        return String.format("Intersection(point=%s, normal=%s, distance=%.3f, material=%s, uv=(%.3f,%.3f))",
                           point, normal, distance, material, u, v);
    }
} 