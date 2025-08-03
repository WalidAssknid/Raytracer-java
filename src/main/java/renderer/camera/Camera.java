package renderer.camera;

import renderer.core.Ray;
import renderer.utils.Matrix4x4;
import renderer.utils.Vector3D;

/**
 * Camera class for 3D rendering.
 * Handles view transformation, ray generation, and camera positioning.
 * 
 * @author 3D Renderer Team
 * @version 1.0
 */
public class Camera {
    private Vector3D position;
    private Vector3D target;
    private Vector3D up;
    private double fov;
    private double aspectRatio;
    private double nearPlane;
    private double farPlane;
    private String name;
    
    // Camera coordinate system
    private Vector3D forward;
    private Vector3D right;
    private Vector3D cameraUp;
    
    // Transformation matrices
    private Matrix4x4 viewMatrix;
    private Matrix4x4 projectionMatrix;
    private Matrix4x4 viewProjectionMatrix;
    
    /**
     * Creates a camera with default properties.
     * 
     * @param position The camera position
     * @param target The point the camera looks at
     * @param fov The field of view in degrees
     */
    public Camera(Vector3D position, Vector3D target, double fov) {
        this(position, target, Vector3D.UP, fov, 16.0/9.0, 0.1, 1000.0, "Camera");
    }
    
    /**
     * Creates a camera with custom properties.
     * 
     * @param position The camera position
     * @param target The point the camera looks at
     * @param up The up vector
     * @param fov The field of view in degrees
     * @param aspectRatio The aspect ratio (width/height)
     * @param nearPlane The near clipping plane
     * @param farPlane The far clipping plane
     * @param name The camera name
     */
    public Camera(Vector3D position, Vector3D target, Vector3D up, double fov,
                  double aspectRatio, double nearPlane, double farPlane, String name) {
        this.position = position;
        this.target = target;
        this.up = up.normalize();
        this.fov = Math.max(1, Math.min(179, fov));
        this.aspectRatio = aspectRatio;
        this.nearPlane = nearPlane;
        this.farPlane = farPlane;
        this.name = name;
        
        updateCameraSystem();
    }
    
    /**
     * Updates the camera coordinate system and matrices.
     */
    private void updateCameraSystem() {
        // Calculate camera coordinate system
        forward = target.subtract(position).normalize();
        right = forward.cross(up).normalize();
        cameraUp = right.cross(forward);
        
        // Update transformation matrices
        updateViewMatrix();
        updateProjectionMatrix();
        updateViewProjectionMatrix();
    }
    
    /**
     * Updates the view matrix.
     */
    private void updateViewMatrix() {
        viewMatrix = Matrix4x4.lookAt(position, target, up);
    }
    
    /**
     * Updates the projection matrix.
     */
    private void updateProjectionMatrix() {
        double fovRadians = Math.toRadians(fov);
        projectionMatrix = Matrix4x4.perspective(fovRadians, aspectRatio, nearPlane, farPlane);
    }
    
    /**
     * Updates the combined view-projection matrix.
     */
    private void updateViewProjectionMatrix() {
        viewProjectionMatrix = projectionMatrix.multiply(viewMatrix);
    }
    
    /**
     * Generates a ray for a given pixel coordinate.
     * 
     * @param x The x pixel coordinate (0 to width-1)
     * @param y The y pixel coordinate (0 to height-1)
     * @param width The image width
     * @param height The image height
     * @return The ray for the pixel
     */
    public Ray getRayForPixel(int x, int y, int width, int height) {
        // Convert pixel coordinates to normalized device coordinates (-1 to 1)
        double ndcX = (2.0 * x) / width - 1.0;
        double ndcY = 1.0 - (2.0 * y) / height;
        
        // Convert to world coordinates
        Vector3D worldPoint = screenToWorld(ndcX, ndcY);
        
        // Create ray from camera position to world point
        return new Ray(position, worldPoint.subtract(position));
    }
    
    /**
     * Generates a ray for a given pixel coordinate with jitter for anti-aliasing.
     * 
     * @param x The x pixel coordinate (0 to width-1)
     * @param y The y pixel coordinate (0 to height-1)
     * @param width The image width
     * @param height The image height
     * @param jitterX The x jitter offset (-0.5 to 0.5)
     * @param jitterY The y jitter offset (-0.5 to 0.5)
     * @return The ray for the pixel with jitter
     */
    public Ray getRayForPixelWithJitter(int x, int y, int width, int height, double jitterX, double jitterY) {
        // Convert pixel coordinates to normalized device coordinates with jitter
        double ndcX = (2.0 * (x + jitterX)) / width - 1.0;
        double ndcY = 1.0 - (2.0 * (y + jitterY)) / height;
        
        // Convert to world coordinates
        Vector3D worldPoint = screenToWorld(ndcX, ndcY);
        
        // Create ray from camera position to world point
        return new Ray(position, worldPoint.subtract(position));
    }
    
    /**
     * Converts screen coordinates to world coordinates.
     * 
     * @param screenX The x screen coordinate (-1 to 1)
     * @param screenY The y screen coordinate (-1 to 1)
     * @return The world point
     */
    private Vector3D screenToWorld(double screenX, double screenY) {
        // Create a point in clip space
        Vector3D clipPoint = new Vector3D(screenX, screenY, -1.0);
        
        // Transform back to world space
        Matrix4x4 inverseVP = viewProjectionMatrix.inverse();
        Vector3D worldPoint = inverseVP.transformPoint(clipPoint);
        
        return worldPoint;
    }
    
    /**
     * Gets the camera position.
     * 
     * @return The camera position
     */
    public Vector3D getPosition() {
        return position;
    }
    
    /**
     * Sets the camera position.
     * 
     * @param position The new position
     */
    public void setPosition(Vector3D position) {
        this.position = position;
        updateCameraSystem();
    }
    
    /**
     * Gets the camera target.
     * 
     * @return The camera target
     */
    public Vector3D getTarget() {
        return target;
    }
    
    /**
     * Sets the camera target.
     * 
     * @param target The new target
     */
    public void setTarget(Vector3D target) {
        this.target = target;
        updateCameraSystem();
    }
    
    /**
     * Gets the camera up vector.
     * 
     * @return The up vector
     */
    public Vector3D getUp() {
        return up;
    }
    
    /**
     * Sets the camera up vector.
     * 
     * @param up The new up vector
     */
    public void setUp(Vector3D up) {
        this.up = up.normalize();
        updateCameraSystem();
    }
    
    /**
     * Gets the field of view.
     * 
     * @return The field of view in degrees
     */
    public double getFov() {
        return fov;
    }
    
    /**
     * Sets the field of view.
     * 
     * @param fov The new field of view in degrees
     */
    public void setFov(double fov) {
        this.fov = Math.max(1, Math.min(179, fov));
        updateCameraSystem();
    }
    
    /**
     * Gets the aspect ratio.
     * 
     * @return The aspect ratio
     */
    public double getAspectRatio() {
        return aspectRatio;
    }
    
    /**
     * Sets the aspect ratio.
     * 
     * @param aspectRatio The new aspect ratio
     */
    public void setAspectRatio(double aspectRatio) {
        this.aspectRatio = aspectRatio;
        updateCameraSystem();
    }
    
    /**
     * Gets the near clipping plane.
     * 
     * @return The near plane distance
     */
    public double getNearPlane() {
        return nearPlane;
    }
    
    /**
     * Sets the near clipping plane.
     * 
     * @param nearPlane The new near plane distance
     */
    public void setNearPlane(double nearPlane) {
        this.nearPlane = nearPlane;
        updateCameraSystem();
    }
    
    /**
     * Gets the far clipping plane.
     * 
     * @return The far plane distance
     */
    public double getFarPlane() {
        return farPlane;
    }
    
    /**
     * Sets the far clipping plane.
     * 
     * @param farPlane The new far plane distance
     */
    public void setFarPlane(double farPlane) {
        this.farPlane = farPlane;
        updateCameraSystem();
    }
    
    /**
     * Gets the forward direction.
     * 
     * @return The forward direction
     */
    public Vector3D getForward() {
        return forward;
    }
    
    /**
     * Gets the right direction.
     * 
     * @return The right direction
     */
    public Vector3D getRight() {
        return right;
    }
    
    /**
     * Gets the camera up direction.
     * 
     * @return The camera up direction
     */
    public Vector3D getCameraUp() {
        return cameraUp;
    }
    
    /**
     * Gets the view matrix.
     * 
     * @return The view matrix
     */
    public Matrix4x4 getViewMatrix() {
        return viewMatrix;
    }
    
    /**
     * Gets the projection matrix.
     * 
     * @return The projection matrix
     */
    public Matrix4x4 getProjectionMatrix() {
        return projectionMatrix;
    }
    
    /**
     * Gets the view-projection matrix.
     * 
     * @return The view-projection matrix
     */
    public Matrix4x4 getViewProjectionMatrix() {
        return viewProjectionMatrix;
    }
    
    /**
     * Gets the camera name.
     * 
     * @return The camera name
     */
    public String getName() {
        return name;
    }
    
    /**
     * Sets the camera name.
     * 
     * @param name The new name
     */
    public void setName(String name) {
        this.name = name;
    }
    
    /**
     * Creates a copy of this camera.
     * 
     * @return A new camera with the same properties
     */
    public Camera copy() {
        return new Camera(position, target, up, fov, aspectRatio, nearPlane, farPlane, name);
    }
    
    /**
     * Moves the camera to a new position.
     * 
     * @param newPosition The new position
     */
    public void moveTo(Vector3D newPosition) {
        Vector3D offset = newPosition.subtract(position);
        position = newPosition;
        target = target.add(offset);
        updateCameraSystem();
    }
    
    /**
     * Rotates the camera around the target point.
     * 
     * @param yaw The yaw angle in radians
     * @param pitch The pitch angle in radians
     */
    public void rotateAroundTarget(double yaw, double pitch) {
        // Calculate current distance to target
        double distance = position.distanceTo(target);
        
        // Calculate new position based on spherical coordinates
        double x = distance * Math.cos(pitch) * Math.sin(yaw);
        double y = distance * Math.sin(pitch);
        double z = distance * Math.cos(pitch) * Math.cos(yaw);
        
        position = target.add(new Vector3D(x, y, z));
        updateCameraSystem();
    }
    
    /**
     * Zooms the camera in or out.
     * 
     * @param factor The zoom factor (>1 to zoom in, <1 to zoom out)
     */
    public void zoom(double factor) {
        Vector3D direction = position.subtract(target).normalize();
        double distance = position.distanceTo(target);
        double newDistance = distance * factor;
        
        position = target.add(direction.multiply(newDistance));
        updateCameraSystem();
    }
    
    @Override
    public String toString() {
        return String.format("Camera(name=%s, position=%s, target=%s, fov=%.1f°, aspect=%.2f)",
                           name, position, target, fov, aspectRatio);
    }
} 