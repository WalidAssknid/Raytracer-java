package renderer.utils;

import java.util.Arrays;

/**
 * 4x4 matrix class for 3D transformations.
 * Supports translation, rotation, scaling, and projection operations.
 * 
 * @author 3D Renderer Team
 * @version 1.0
 */
public class Matrix4x4 {
    private final double[][] data;
    
    // Predefined matrices
    public static final Matrix4x4 IDENTITY = new Matrix4x4();
    
    /**
     * Creates an identity matrix.
     */
    public Matrix4x4() {
        data = new double[4][4];
        data[0][0] = 1.0;
        data[1][1] = 1.0;
        data[2][2] = 1.0;
        data[3][3] = 1.0;
    }
    
    /**
     * Creates a matrix from a 2D array.
     * 
     * @param matrix The 4x4 array of values
     * @throws IllegalArgumentException if array is not 4x4
     */
    public Matrix4x4(double[][] matrix) {
        if (matrix.length != 4 || matrix[0].length != 4) {
            throw new IllegalArgumentException("Matrix must be 4x4");
        }
        data = new double[4][4];
        for (int i = 0; i < 4; i++) {
            System.arraycopy(matrix[i], 0, data[i], 0, 4);
        }
    }
    
    /**
     * Creates a translation matrix.
     * 
     * @param x X translation
     * @param y Y translation
     * @param z Z translation
     * @return Translation matrix
     */
    public static Matrix4x4 translation(double x, double y, double z) {
        Matrix4x4 matrix = new Matrix4x4();
        matrix.data[0][3] = x;
        matrix.data[1][3] = y;
        matrix.data[2][3] = z;
        return matrix;
    }
    
    /**
     * Creates a translation matrix from a vector.
     * 
     * @param translation The translation vector
     * @return Translation matrix
     */
    public static Matrix4x4 translation(Vector3D translation) {
        return translation(translation.x, translation.y, translation.z);
    }
    
    /**
     * Creates a scaling matrix.
     * 
     * @param x X scale factor
     * @param y Y scale factor
     * @param z Z scale factor
     * @return Scaling matrix
     */
    public static Matrix4x4 scaling(double x, double y, double z) {
        Matrix4x4 matrix = new Matrix4x4();
        matrix.data[0][0] = x;
        matrix.data[1][1] = y;
        matrix.data[2][2] = z;
        return matrix;
    }
    
    /**
     * Creates a uniform scaling matrix.
     * 
     * @param scale The scale factor
     * @return Scaling matrix
     */
    public static Matrix4x4 scaling(double scale) {
        return scaling(scale, scale, scale);
    }
    
    /**
     * Creates a rotation matrix around the X axis.
     * 
     * @param angle The rotation angle in radians
     * @return Rotation matrix
     */
    public static Matrix4x4 rotationX(double angle) {
        Matrix4x4 matrix = new Matrix4x4();
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        matrix.data[1][1] = cos;
        matrix.data[1][2] = -sin;
        matrix.data[2][1] = sin;
        matrix.data[2][2] = cos;
        return matrix;
    }
    
    /**
     * Creates a rotation matrix around the Y axis.
     * 
     * @param angle The rotation angle in radians
     * @return Rotation matrix
     */
    public static Matrix4x4 rotationY(double angle) {
        Matrix4x4 matrix = new Matrix4x4();
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        matrix.data[0][0] = cos;
        matrix.data[0][2] = sin;
        matrix.data[2][0] = -sin;
        matrix.data[2][2] = cos;
        return matrix;
    }
    
    /**
     * Creates a rotation matrix around the Z axis.
     * 
     * @param angle The rotation angle in radians
     * @return Rotation matrix
     */
    public static Matrix4x4 rotationZ(double angle) {
        Matrix4x4 matrix = new Matrix4x4();
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        matrix.data[0][0] = cos;
        matrix.data[0][1] = -sin;
        matrix.data[1][0] = sin;
        matrix.data[1][1] = cos;
        return matrix;
    }
    
    /**
     * Creates a rotation matrix from Euler angles.
     * 
     * @param x X rotation in radians
     * @param y Y rotation in radians
     * @param z Z rotation in radians
     * @return Rotation matrix
     */
    public static Matrix4x4 rotation(double x, double y, double z) {
        return rotationZ(z).multiply(rotationY(y)).multiply(rotationX(x));
    }
    
    /**
     * Creates a rotation matrix from an axis and angle.
     * 
     * @param axis The rotation axis (should be unit length)
     * @param angle The rotation angle in radians
     * @return Rotation matrix
     */
    public static Matrix4x4 rotation(Vector3D axis, double angle) {
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        double oneMinusCos = 1.0 - cos;
        
        Matrix4x4 matrix = new Matrix4x4();
        matrix.data[0][0] = cos + axis.x * axis.x * oneMinusCos;
        matrix.data[0][1] = axis.x * axis.y * oneMinusCos - axis.z * sin;
        matrix.data[0][2] = axis.x * axis.z * oneMinusCos + axis.y * sin;
        
        matrix.data[1][0] = axis.y * axis.x * oneMinusCos + axis.z * sin;
        matrix.data[1][1] = cos + axis.y * axis.y * oneMinusCos;
        matrix.data[1][2] = axis.y * axis.z * oneMinusCos - axis.x * sin;
        
        matrix.data[2][0] = axis.z * axis.x * oneMinusCos - axis.y * sin;
        matrix.data[2][1] = axis.z * axis.y * oneMinusCos + axis.x * sin;
        matrix.data[2][2] = cos + axis.z * axis.z * oneMinusCos;
        
        return matrix;
    }
    
    /**
     * Creates a look-at matrix for camera positioning.
     * 
     * @param eye The camera position
     * @param target The target point to look at
     * @param up The up vector
     * @return Look-at matrix
     */
    public static Matrix4x4 lookAt(Vector3D eye, Vector3D target, Vector3D up) {
        Vector3D forward = target.subtract(eye).normalize();
        Vector3D right = forward.cross(up).normalize();
        Vector3D newUp = right.cross(forward);
        
        Matrix4x4 matrix = new Matrix4x4();
        matrix.data[0][0] = right.x;
        matrix.data[0][1] = right.y;
        matrix.data[0][2] = right.z;
        
        matrix.data[1][0] = newUp.x;
        matrix.data[1][1] = newUp.y;
        matrix.data[1][2] = newUp.z;
        
        matrix.data[2][0] = -forward.x;
        matrix.data[2][1] = -forward.y;
        matrix.data[2][2] = -forward.z;
        
        matrix.data[0][3] = -right.dot(eye);
        matrix.data[1][3] = -newUp.dot(eye);
        matrix.data[2][3] = forward.dot(eye);
        
        return matrix;
    }
    
    /**
     * Creates a perspective projection matrix.
     * 
     * @param fov Field of view in radians
     * @param aspect Aspect ratio (width / height)
     * @param near Near plane distance
     * @param far Far plane distance
     * @return Perspective matrix
     */
    public static Matrix4x4 perspective(double fov, double aspect, double near, double far) {
        Matrix4x4 matrix = new Matrix4x4();
        double tanHalfFov = Math.tan(fov / 2.0);
        
        matrix.data[0][0] = 1.0 / (aspect * tanHalfFov);
        matrix.data[1][1] = 1.0 / tanHalfFov;
        matrix.data[2][2] = -(far + near) / (far - near);
        matrix.data[2][3] = -2.0 * far * near / (far - near);
        matrix.data[3][2] = -1.0;
        matrix.data[3][3] = 0.0;
        
        return matrix;
    }
    
    /**
     * Creates an orthographic projection matrix.
     * 
     * @param left Left plane
     * @param right Right plane
     * @param bottom Bottom plane
     * @param top Top plane
     * @param near Near plane
     * @param far Far plane
     * @return Orthographic matrix
     */
    public static Matrix4x4 orthographic(double left, double right, double bottom, double top, double near, double far) {
        Matrix4x4 matrix = new Matrix4x4();
        
        matrix.data[0][0] = 2.0 / (right - left);
        matrix.data[1][1] = 2.0 / (top - bottom);
        matrix.data[2][2] = -2.0 / (far - near);
        
        matrix.data[0][3] = -(right + left) / (right - left);
        matrix.data[1][3] = -(top + bottom) / (top - bottom);
        matrix.data[2][3] = -(far + near) / (far - near);
        
        return matrix;
    }
    
    /**
     * Matrix multiplication.
     * 
     * @param other The matrix to multiply with
     * @return The product matrix
     */
    public Matrix4x4 multiply(Matrix4x4 other) {
        Matrix4x4 result = new Matrix4x4();
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                result.data[i][j] = data[i][0] * other.data[0][j] +
                                   data[i][1] * other.data[1][j] +
                                   data[i][2] * other.data[2][j] +
                                   data[i][3] * other.data[3][j];
            }
        }
        return result;
    }
    
    /**
     * Transforms a point (includes translation).
     * 
     * @param point The point to transform
     * @return The transformed point
     */
    public Vector3D transformPoint(Vector3D point) {
        double x = data[0][0] * point.x + data[0][1] * point.y + data[0][2] * point.z + data[0][3];
        double y = data[1][0] * point.x + data[1][1] * point.y + data[1][2] * point.z + data[1][3];
        double z = data[2][0] * point.x + data[2][1] * point.y + data[2][2] * point.z + data[2][3];
        double w = data[3][0] * point.x + data[3][1] * point.y + data[3][2] * point.z + data[3][3];
        
        if (Math.abs(w) < 1e-6) {
            return Vector3D.ZERO; // Point at infinity
        }
        
        return new Vector3D(x / w, y / w, z / w);
    }
    
    /**
     * Transforms a vector (excludes translation).
     * 
     * @param vector The vector to transform
     * @return The transformed vector
     */
    public Vector3D transformVector(Vector3D vector) {
        double x = data[0][0] * vector.x + data[0][1] * vector.y + data[0][2] * vector.z;
        double y = data[1][0] * vector.x + data[1][1] * vector.y + data[1][2] * vector.z;
        double z = data[2][0] * vector.x + data[2][1] * vector.y + data[2][2] * vector.z;
        
        return new Vector3D(x, y, z);
    }
    
    /**
     * Transforms a normal vector (inverse transpose).
     * 
     * @param normal The normal to transform
     * @return The transformed normal
     */
    public Vector3D transformNormal(Vector3D normal) {
        Matrix4x4 inverse = inverse();
        Matrix4x4 transpose = inverse.transpose();
        return transpose.transformVector(normal).normalize();
    }
    
    /**
     * Calculates the transpose of this matrix.
     * 
     * @return The transposed matrix
     */
    public Matrix4x4 transpose() {
        Matrix4x4 result = new Matrix4x4();
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                result.data[i][j] = data[j][i];
            }
        }
        return result;
    }
    
    /**
     * Calculates the determinant of this matrix.
     * 
     * @return The determinant
     */
    public double determinant() {
        double det = 0;
        for (int i = 0; i < 4; i++) {
            det += data[0][i] * cofactor(0, i);
        }
        return det;
    }
    
    /**
     * Calculates the cofactor of a matrix element.
     * 
     * @param row The row index
     * @param col The column index
     * @return The cofactor
     */
    private double cofactor(int row, int col) {
        double[][] minor = new double[3][3];
        int minorRow = 0;
        for (int i = 0; i < 4; i++) {
            if (i == row) continue;
            int minorCol = 0;
            for (int j = 0; j < 4; j++) {
                if (j == col) continue;
                minor[minorRow][minorCol] = data[i][j];
                minorCol++;
            }
            minorRow++;
        }
        
        double minorDet = minor[0][0] * (minor[1][1] * minor[2][2] - minor[1][2] * minor[2][1]) -
                         minor[0][1] * (minor[1][0] * minor[2][2] - minor[1][2] * minor[2][0]) +
                         minor[0][2] * (minor[1][0] * minor[2][1] - minor[1][1] * minor[2][0]);
        
        return ((row + col) % 2 == 0 ? 1 : -1) * minorDet;
    }
    
    /**
     * Calculates the inverse of this matrix.
     * 
     * @return The inverse matrix
     * @throws ArithmeticException if matrix is not invertible
     */
    public Matrix4x4 inverse() {
        double det = determinant();
        if (Math.abs(det) < 1e-6) {
            throw new ArithmeticException("Matrix is not invertible");
        }
        
        Matrix4x4 result = new Matrix4x4();
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                result.data[i][j] = cofactor(j, i) / det;
            }
        }
        return result;
    }
    
    /**
     * Gets a matrix element.
     * 
     * @param row The row index (0-3)
     * @param col The column index (0-3)
     * @return The matrix element
     */
    public double get(int row, int col) {
        return data[row][col];
    }
    
    /**
     * Sets a matrix element.
     * 
     * @param row The row index (0-3)
     * @param col The column index (0-3)
     * @param value The new value
     */
    public void set(int row, int col, double value) {
        data[row][col] = value;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Matrix4x4 other = (Matrix4x4) obj;
        return Arrays.deepEquals(data, other.data);
    }
    
    @Override
    public int hashCode() {
        return Arrays.deepHashCode(data);
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Matrix4x4[\n");
        for (int i = 0; i < 4; i++) {
            sb.append("  [");
            for (int j = 0; j < 4; j++) {
                sb.append(String.format("%8.3f", data[i][j]));
                if (j < 3) sb.append(", ");
            }
            sb.append("]\n");
        }
        sb.append("]");
        return sb.toString();
    }
} 