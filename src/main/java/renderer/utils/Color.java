package renderer.utils;



/**
 * Color class for 3D rendering with RGB components and various operations.
 * Provides color arithmetic, blending, and conversion utilities.
 * 
 * @author 3D Renderer Team
 * @version 1.0
 */
public class Color {
    public final double r, g, b;
    
    // Predefined colors
    public static final Color BLACK = new Color(0, 0, 0);
    public static final Color WHITE = new Color(1, 1, 1);
    public static final Color RED = new Color(1, 0, 0);
    public static final Color GREEN = new Color(0, 1, 0);
    public static final Color BLUE = new Color(0, 0, 1);
    public static final Color YELLOW = new Color(1, 1, 0);
    public static final Color CYAN = new Color(0, 1, 1);
    public static final Color MAGENTA = new Color(1, 0, 1);
    public static final Color GRAY = new Color(0.5, 0.5, 0.5);
    
    /**
     * Creates a color with RGB components in range [0, 1].
     * 
     * @param r Red component (0-1)
     * @param g Green component (0-1)
     * @param b Blue component (0-1)
     */
    public Color(double r, double g, double b) {
        this.r = Math.max(0, Math.min(1, r));
        this.g = Math.max(0, Math.min(1, g));
        this.b = Math.max(0, Math.min(1, b));
    }
    
    /**
     * Creates a color from AWT Color.
     * 
     * @param awtColor The AWT color
     */
    public Color(java.awt.Color awtColor) {
        this.r = awtColor.getRed() / 255.0;
        this.g = awtColor.getGreen() / 255.0;
        this.b = awtColor.getBlue() / 255.0;
    }
    
    /**
     * Creates a color from RGB values in range [0, 255].
     * 
     * @param r Red component (0-255)
     * @param g Green component (0-255)
     * @param b Blue component (0-255)
     * @return Color with normalized components
     */
    public static Color fromRGB(int r, int g, int b) {
        return new Color(r / 255.0, g / 255.0, b / 255.0);
    }
    
    /**
     * Creates a color from HSV values.
     * 
     * @param h Hue (0-360)
     * @param s Saturation (0-1)
     * @param v Value (0-1)
     * @return Color in RGB space
     */
    public static Color fromHSV(double h, double s, double v) {
        h = h % 360;
        if (h < 0) h += 360;
        
        double c = v * s;
        double x = c * (1 - Math.abs((h / 60) % 2 - 1));
        double m = v - c;
        
        double r, g, b;
        if (h < 60) {
            r = c; g = x; b = 0;
        } else if (h < 120) {
            r = x; g = c; b = 0;
        } else if (h < 180) {
            r = 0; g = c; b = x;
        } else if (h < 240) {
            r = 0; g = x; b = c;
        } else if (h < 300) {
            r = x; g = 0; b = c;
        } else {
            r = c; g = 0; b = x;
        }
        
        return new Color(r + m, g + m, b + m);
    }
    
    /**
     * Creates a random color.
     * 
     * @return A random color
     */
    public static Color random() {
        return new Color(Math.random(), Math.random(), Math.random());
    }
    
    /**
     * Creates a color from a grayscale value.
     * 
     * @param gray Grayscale value (0-1)
     * @return Grayscale color
     */
    public static Color gray(double gray) {
        return new Color(gray, gray, gray);
    }
    
    // Color arithmetic
    
    /**
     * Color addition (component-wise).
     * 
     * @param other The color to add
     * @return The sum color
     */
    public Color add(Color other) {
        return new Color(r + other.r, g + other.g, b + other.b);
    }
    
    /**
     * Color subtraction (component-wise).
     * 
     * @param other The color to subtract
     * @return The difference color
     */
    public Color subtract(Color other) {
        return new Color(r - other.r, g - other.g, b - other.b);
    }
    
    /**
     * Color multiplication (component-wise).
     * 
     * @param other The color to multiply with
     * @return The product color
     */
    public Color multiply(Color other) {
        return new Color(r * other.r, g * other.g, b * other.b);
    }
    
    /**
     * Scalar multiplication.
     * 
     * @param scalar The scalar to multiply by
     * @return The scaled color
     */
    public Color multiply(double scalar) {
        return new Color(r * scalar, g * scalar, b * scalar);
    }
    
    /**
     * Color division (component-wise).
     * 
     * @param other The color to divide by
     * @return The quotient color
     */
    public Color divide(Color other) {
        return new Color(
            other.r != 0 ? r / other.r : 0,
            other.g != 0 ? g / other.g : 0,
            other.b != 0 ? b / other.b : 0
        );
    }
    
    /**
     * Scalar division.
     * 
     * @param scalar The scalar to divide by
     * @return The scaled color
     */
    public Color divide(double scalar) {
        if (scalar == 0) {
            return BLACK;
        }
        return new Color(r / scalar, g / scalar, b / scalar);
    }
    
    /**
     * Linear interpolation between two colors.
     * 
     * @param other The other color
     * @param t Interpolation factor (0-1)
     * @return Interpolated color
     */
    public Color lerp(Color other, double t) {
        return new Color(
            r + (other.r - r) * t,
            g + (other.g - g) * t,
            b + (other.b - b) * t
        );
    }
    
    /**
     * Blend two colors using alpha blending.
     * 
     * @param other The other color
     * @param alpha The alpha value (0-1)
     * @return Blended color
     */
    public Color blend(Color other, double alpha) {
        return lerp(other, alpha);
    }
    
    /**
     * Screen blend mode (lightens the result).
     * 
     * @param other The other color
     * @return Screened color
     */
    public Color screen(Color other) {
        return new Color(
            1 - (1 - r) * (1 - other.r),
            1 - (1 - g) * (1 - other.g),
            1 - (1 - b) * (1 - other.b)
        );
    }
    
    /**
     * Overlay blend mode.
     * 
     * @param other The other color
     * @return Overlayed color
     */
    public Color overlay(Color other) {
        return new Color(
            r < 0.5 ? 2 * r * other.r : 1 - 2 * (1 - r) * (1 - other.r),
            g < 0.5 ? 2 * g * other.g : 1 - 2 * (1 - g) * (1 - other.g),
            b < 0.5 ? 2 * b * other.b : 1 - 2 * (1 - b) * (1 - other.b)
        );
    }
    
    /**
     * Soft light blend mode.
     * 
     * @param other The other color
     * @return Soft lighted color
     */
    public Color softLight(Color other) {
        return new Color(
            other.r < 0.5 ? 2 * r * other.r + r * r * (1 - 2 * other.r) : Math.sqrt(r) * (2 * other.r - 1) + 2 * r * (1 - other.r),
            other.g < 0.5 ? 2 * g * other.g + g * g * (1 - 2 * other.g) : Math.sqrt(g) * (2 * other.g - 1) + 2 * g * (1 - other.g),
            other.b < 0.5 ? 2 * b * other.b + b * b * (1 - 2 * other.b) : Math.sqrt(b) * (2 * other.b - 1) + 2 * b * (1 - other.b)
        );
    }
    
    // Color space conversions
    
    /**
     * Converts to HSV color space.
     * 
     * @return Array [h, s, v] where h is in degrees
     */
    public double[] toHSV() {
        double max = Math.max(Math.max(r, g), b);
        double min = Math.min(Math.min(r, g), b);
        double delta = max - min;
        
        double h = 0;
        if (delta != 0) {
            if (max == r) {
                h = 60 * (((g - b) / delta) % 6);
            } else if (max == g) {
                h = 60 * ((b - r) / delta + 2);
            } else {
                h = 60 * ((r - g) / delta + 4);
            }
        }
        
        double s = max == 0 ? 0 : delta / max;
        double v = max;
        
        return new double[]{h, s, v};
    }
    
    /**
     * Converts to grayscale using luminance weights.
     * 
     * @return Grayscale color
     */
    public Color toGrayscale() {
        double gray = 0.299 * r + 0.587 * g + 0.114 * b;
        return new Color(gray, gray, gray);
    }
    
    /**
     * Gets the luminance of the color.
     * 
     * @return Luminance value (0-1)
     */
    public double getLuminance() {
        return 0.299 * r + 0.587 * g + 0.114 * b;
    }
    
    /**
     * Gets the brightness of the color.
     * 
     * @return Brightness value (0-1)
     */
    public double getBrightness() {
        return Math.max(Math.max(r, g), b);
    }
    
    /**
     * Gets the saturation of the color.
     * 
     * @return Saturation value (0-1)
     */
    public double getSaturation() {
        double max = Math.max(Math.max(r, g), b);
        double min = Math.min(Math.min(r, g), b);
        return max == 0 ? 0 : (max - min) / max;
    }
    
    // Utility operations
    
    /**
     * Clamps color components to a range.
     * 
     * @param min Minimum value
     * @param max Maximum value
     * @return Clamped color
     */
    public Color clamp(double min, double max) {
        return new Color(
            Math.max(min, Math.min(max, r)),
            Math.max(min, Math.min(max, g)),
            Math.max(min, Math.min(max, b))
        );
    }
    
    /**
     * Applies gamma correction.
     * 
     * @param gamma The gamma value
     * @return Gamma-corrected color
     */
    public Color gammaCorrect(double gamma) {
        return new Color(
            Math.pow(r, 1.0 / gamma),
            Math.pow(g, 1.0 / gamma),
            Math.pow(b, 1.0 / gamma)
        );
    }
    
    /**
     * Applies tone mapping using Reinhard operator.
     * 
     * @param exposure The exposure value
     * @return Tone-mapped color
     */
    public Color toneMap(double exposure) {
        Color exposed = multiply(exposure);
        return new Color(
            exposed.r / (1 + exposed.r),
            exposed.g / (1 + exposed.g),
            exposed.b / (1 + exposed.b)
        );
    }
    
    /**
     * Converts to AWT Color.
     * 
     * @return AWT Color object
     */
    public java.awt.Color toAWTColor() {
        return new java.awt.Color(
            (int) (r * 255),
            (int) (g * 255),
            (int) (b * 255)
        );
    }
    
    /**
     * Converts to RGB integer.
     * 
     * @return RGB integer (0xRRGGBB)
     */
    public int toRGB() {
        return ((int) (r * 255) << 16) |
               ((int) (g * 255) << 8) |
               (int) (b * 255);
    }
    
    /**
     * Gets RGB components as integers.
     * 
     * @return Array [r, g, b] with values 0-255
     */
    public int[] toRGBArray() {
        return new int[]{
            (int) (r * 255),
            (int) (g * 255),
            (int) (b * 255)
        };
    }
    
    // Object methods
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Color other = (Color) obj;
        return Double.compare(other.r, r) == 0 &&
               Double.compare(other.g, g) == 0 &&
               Double.compare(other.b, b) == 0;
    }
    
    @Override
    public int hashCode() {
        return Double.hashCode(r) * 31 * 31 + Double.hashCode(g) * 31 + Double.hashCode(b);
    }
    
    @Override
    public String toString() {
        return String.format("Color(%.3f, %.3f, %.3f)", r, g, b);
    }
} 