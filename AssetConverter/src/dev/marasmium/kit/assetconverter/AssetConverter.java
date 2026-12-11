/**
 * File:        AssetConverter.java
 * Author:      MarasmiumDev (info@marasmium.dev)
 * Created:     2026.04.21
 * Purpose:     Defines the main class and entry point of the MarasmiumKit's asset converter program
 */

package dev.marasmium.kit.assetconverter;

import dev.marasmium.kit.applib.App;
import dev.marasmium.kit.applib.assets.Animation;
import dev.marasmium.kit.applib.assets.AudioTrack;
import dev.marasmium.kit.applib.assets.Glyph;
import dev.marasmium.kit.applib.assets.Typeface;
import dev.marasmium.kit.applib.data.Colour;
import dev.marasmium.kit.applib.data.Vector;

import javax.imageio.ImageIO;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * The main class of the MarasmiumKit's asset converter program
 */
public class AssetConverter {

    /**
     * The main entry point of the AssetConverter program
     */
    static void main() {
        System.out.println("MarasmiumKit Asset Converter");
        Scanner commandLine = new Scanner(System.in);
        boolean running = true;
        while (running) {
            System.out.println("1. Audio");
            System.out.println("2. Animation");
            System.out.println("3. Typeface");
            System.out.println("4. Exit");
            System.out.print("Mode: ");
            String modeStr;
            try {
                modeStr = commandLine.nextLine();
            } catch (NoSuchElementException | IllegalStateException _) {
                System.out.println("No user input available");
                return;
            }
            int mode;
            try {
                mode = Integer.parseInt(modeStr);
            } catch (NumberFormatException _) {
                System.out.println("Invalid mode");
                return;
            }
            if (mode < 1 || mode > 4) {
                System.out.println("Invalid mode");
                return;
            }
            switch (mode) {
                case 1:
                    if (!convertAudio(commandLine)) {
                        System.out.println("Failed to convert audio file");
                    }
                    break;
                case 2:
                    if (!convertAnimation(commandLine)) {
                        System.out.println("Failed to convert animation file");
                    }
                    break;
                case 3:
                    if (!convertTypeface(commandLine)) {
                        System.out.println("Failed to convert typeface");
                    }
                    break;
                case 4:
                    running = false;
                    break;
            }
        }
        App.Assets.destroy();
    }

    /**
     * Convert a common audio file readable by the base JVM to the MarasmiumKit's custom audio file format
     * @param commandLine Scanner for reading command line input
     * @return Whether a file was converted successfully
     */
    private static boolean convertAudio(Scanner commandLine) {
        System.out.print("Input file path: ");
        String inputFilePath;
        try {
            inputFilePath = commandLine.nextLine();
        } catch (NoSuchElementException | IllegalStateException _) {
            System.out.println("No user input available");
            return false;
        }
        File inputFile = new File(inputFilePath);
        if (!inputFile.canRead()) {
            System.out.println("Failed to open input file");
            return false;
        }
        AudioInputStream inputStream;
        try {
            inputStream = AudioSystem.getAudioInputStream(inputFile);
        } catch (IOException | UnsupportedAudioFileException _) {
            System.out.println("Failed to read input file format");
            return false;
        }
        AudioFormat inputFormat = inputStream.getFormat();
        if (inputFormat == null) {
            System.out.println("Failed to read input file format");
            return false;
        }
        int inputSize;
        try {
            inputSize = inputStream.available();
        } catch (IOException _) {
            System.out.println("Failed to read input file size");
            return false;
        }
        System.out.println("Read audio file (" + inputSize + "B), format:");
        System.out.println("Input sample rate: " + inputFormat.getSampleRate() + "Hz");
        System.out.println("Input sample size: " + (inputFormat.getSampleSizeInBits() / 8) + "B");
        System.out.println("Input channel count: " + inputFormat.getChannels());
        System.out.print("Output sample rate (Hz): ");
        String sampleRateStr;
        try {
            sampleRateStr = commandLine.nextLine();
        } catch (NoSuchElementException | IllegalStateException _) {
            System.out.println("No user input available");
            return false;
        }
        int sampleRate;
        try {
            sampleRate = Integer.parseInt(sampleRateStr);
        } catch (NumberFormatException _) {
            System.out.println("Failed to parse new sample rate");
            return false;
        }
        System.out.print("Output sample size (B): ");
        String sampleSizeStr;
        try {
            sampleSizeStr = commandLine.nextLine();
        } catch (NoSuchElementException | IllegalStateException _) {
            System.out.println("No user input available");
            return false;
        }
        int sampleSize;
        try {
            sampleSize = Integer.parseInt(sampleSizeStr);
        } catch (NumberFormatException _) {
            System.out.println("Failed to parse new sample size");
            return false;
        }
        System.out.print("Output channel count: ");
        String channelCountStr;
        try {
            channelCountStr = commandLine.nextLine();
        } catch (NoSuchElementException | IllegalStateException _) {
            System.out.println("No user input available");
            return false;
        }
        int channelCount;
        try {
            channelCount = Integer.parseInt(channelCountStr);
        } catch (NumberFormatException _) {
            System.out.println("Failed to parse new channel count");
            return false;
        }
        AudioFormat outputFormat = new AudioFormat(sampleRate, 8 * sampleSize, channelCount, true, false);
        if (!AudioSystem.isConversionSupported(inputFormat, outputFormat)) {
            System.out.println("Invalid format conversion");
            return false;
        }
        AudioInputStream outputStream;
        try {
            outputStream = AudioSystem.getAudioInputStream(outputFormat, inputStream);
        } catch (IllegalArgumentException _) {
            System.out.println("Failed to open conversion stream");
            return false;
        }
        byte[] data;
        try {
            data = outputStream.readAllBytes();
            outputStream.close();
            inputStream.close();
        } catch (IOException | OutOfMemoryError _) {
            System.out.println("Failed to perform conversion");
            return false;
        }
        AudioTrack track = new AudioTrack();
        if (!track.initialize(sampleRate, sampleSize, channelCount, data)) {
            System.out.println("Failed to initialize audio track");
            return false;
        }
        System.out.println("Generated audio track: " + track);
        System.out.print("Output file path: ");
        String outputFilePath;
        try {
            outputFilePath = commandLine.nextLine();
        } catch (NoSuchElementException | IllegalStateException _) {
            System.out.println("No user input available");
            return false;
        }
        if (!App.Assets.writeAudioTrack(track, outputFilePath)) {
            System.out.println("Failed to write converted audio file");
            return false;
        }
        track.destroy();
        return true;
    }

    /**
     * Convert a common image file readable by the base JVM to the MarasmiumKit's custom animation file format
     * @param commandLine Scanner for reading command line input
     * @return Whether a file was converted successfully
     */
    private static boolean convertAnimation(Scanner commandLine) {
        System.out.print("Input file path: ");
        String inputFilePath;
        try {
            inputFilePath = commandLine.nextLine();
        } catch (NoSuchElementException | IllegalStateException _) {
            System.out.println("No user input available");
            return false;
        }
        File inputFile = new File(inputFilePath);
        if (!inputFile.canRead()) {
            System.out.println("Failed to open input file");
            return false;
        }
        BufferedImage inputImage;
        try {
            inputImage = ImageIO.read(inputFile);
        } catch (IllegalArgumentException | IOException _) {
            System.out.println("Failed to read image from input file");
            return false;
        }
        if (inputImage == null) {
            return false;
        }
        System.out.println("Read image file (" + inputFile.length() + "B), format:");
        System.out.println("Input dimensions: " + inputImage.getWidth() + "x" + inputImage.getHeight() + "pixels");
        System.out.println("Input image type: " + inputImage.getType());
        System.out.print("Target FPS: ");
        String targetFPSStr;
        try {
            targetFPSStr = commandLine.nextLine();
        } catch (NoSuchElementException | IllegalStateException _) {
            System.out.println("No user input available");
            return false;
        }
        int targetFPS;
        try {
            targetFPS = Integer.parseInt(targetFPSStr);
        } catch (NumberFormatException _) {
            System.out.println("Failed to parse new target FPS");
            return false;
        }
        System.out.print("Output frame width: ");
        String frameWidthStr;
        try {
            frameWidthStr = commandLine.nextLine();
        } catch (NoSuchElementException | IllegalStateException _) {
            System.out.println("No user input available");
            return false;
        }
        int frameWidth;
        try {
            frameWidth = Integer.parseInt(frameWidthStr);
        } catch (NumberFormatException _) {
            System.out.println("Failed to parse new frame width");
            return false;
        }
        if (frameWidth <= 0) {
            System.out.println("Invalid output frame width");
            return false;
        }
        System.out.print("Output frame height: ");
        String frameHeightStr;
        try {
            frameHeightStr = commandLine.nextLine();
        } catch (NoSuchElementException | IllegalStateException _) {
            System.out.println("No user input available");
            return false;
        }
        int frameHeight;
        try {
            frameHeight = Integer.parseInt(frameHeightStr);
        } catch (NumberFormatException _) {
            System.out.println("Failed to parse new frame height");
            return false;
        }
        if (frameHeight <= 0) {
            System.out.println("Invalid output frame height");
            return false;
        }
        System.out.print("Output sheet width: ");
        String sheetWidthStr;
        try {
            sheetWidthStr = commandLine.nextLine();
        } catch (NoSuchElementException | IllegalStateException _) {
            System.out.println("No user input available");
            return false;
        }
        int sheetWidth;
        try {
            sheetWidth = Integer.parseInt(sheetWidthStr);
        } catch (NumberFormatException _) {
            System.out.println("Failed to parse new sheet width");
            return false;
        }
        if (sheetWidth <= 0) {
            System.out.println("Invalid output sheet width");
            return false;
        }
        System.out.print("Output sheet height: ");
        String sheetHeightStr;
        try {
            sheetHeightStr = commandLine.nextLine();
        } catch (NoSuchElementException | IllegalStateException _) {
            System.out.println("No user input available");
            return false;
        }
        int sheetHeight;
        try {
            sheetHeight = Integer.parseInt(sheetHeightStr);
        } catch (NumberFormatException _) {
            System.out.println("Failed to parse new sheet height");
            return false;
        }
        if (sheetHeight <= 0) {
            System.out.println("Invalid output sheet height");
            return false;
        }
        System.out.print("Output frame count: ");
        String frameCountStr;
        try {
            frameCountStr = commandLine.nextLine();
        } catch (NoSuchElementException | IllegalStateException _) {
            System.out.println("No user input available");
            return false;
        }
        int frameCount;
        try {
            frameCount = Integer.parseInt(frameCountStr);
        } catch (NumberFormatException _) {
            System.out.println("Failed to parse new frame count");
            return false;
        }
        int imageWidth = sheetWidth * frameWidth;
        int imageHeight = sheetHeight * frameHeight;
        BufferedImage convertedImage = new BufferedImage(imageWidth, imageHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = convertedImage.createGraphics();
        g.drawImage(inputImage, 0, 0, imageWidth, imageHeight, null);
        g.dispose();
        Colour[] data = new Colour[imageWidth * imageHeight];
        int dataIndex = 0;
        for (int y = imageHeight - 1; y >= 0; y--) {
            for (int x = 0; x < imageWidth; x++) {
                int ARGB = convertedImage.getRGB(x, y);
                int red = (ARGB >> 16) & 0xFF;
                int green = (ARGB >> 8) & 0xFF;
                int blue = ARGB & 0xFF;
                int alpha = (ARGB >> 24) & 0xFF;
                data[dataIndex] = Colour.Channels(red, green, blue, alpha);
                dataIndex++;
            }
        }
        Animation animation = new Animation();
        if (!animation.initialize(targetFPS, Vector.Cartesian(sheetWidth, sheetHeight),
                Vector.Cartesian((float)(imageWidth / sheetWidth), (float)(imageHeight / sheetHeight)), frameCount,
                data)) {
            System.out.println("Failed to initialize animation");
            return false;
        }
        System.out.println("Generated animation: " + animation);
        System.out.print("Output file path: ");
        String outputFilePath;
        try {
            outputFilePath = commandLine.nextLine();
        } catch (NoSuchElementException | IllegalStateException _) {
            System.out.println("No user input available");
            return false;
        }
        if (!App.Assets.writeAnimation(animation, outputFilePath)) {
            System.out.println("Failed to write converted animation file");
            return false;
        }
        animation.destroy();
        return true;
    }

    /**
     * Convert a common font file readable by the base JVM to the MarasmiumKit's custom typeface file format
     * @param commandLine Scanner for reading command line input
     * @return Whether a file was converted successfully
     */
    private static boolean convertTypeface(Scanner commandLine) {
        System.out.print("Input file path: ");
        String inputFilePath;
        try {
            inputFilePath = commandLine.nextLine();
        } catch (NoSuchElementException | IllegalStateException _) {
            System.out.println("No user input available");
            return false;
        }
        File inputFile = new File(inputFilePath);
        if (!inputFile.canRead()) {
            System.out.println("Failed to open input file");
            return false;
        }
        System.out.print("Input font size: ");
        String fontSizeStr;
        try {
            fontSizeStr = commandLine.nextLine();
        } catch (NoSuchElementException | IllegalStateException _) {
            System.out.println("No user input available");
            return false;
        }
        float fontSize;
        try {
            fontSize = Float.parseFloat(fontSizeStr);
        } catch (NumberFormatException _) {
            System.out.println("Failed to parse font size");
            return false;
        }
        if (fontSize <= 0.0f) {
            System.out.println("Invalid font size");
            return false;
        }
        Font inputFont;
        try {
            inputFont = Font.createFont(Font.TRUETYPE_FONT, inputFile).deriveFont(fontSize);
        } catch (IllegalArgumentException | IOException | FontFormatException _) {
            System.out.println("Failed to load TrueType font from input file");
            return false;
        }
        System.out.println("Read font file (" + inputFile.length() + "B), format:");
        System.out.println("Input font name: " + inputFont.getName());
        System.out.println("Input font size: " + inputFont.getSize());
        System.out.println("Input font glyph count: " + inputFont.getNumGlyphs());
        System.out.print("Output colour: ");
        String colourStr;
        try {
            colourStr = commandLine.nextLine();
        } catch (NoSuchElementException | IllegalStateException _) {
            System.out.println("No user input available");
            return false;
        }
        Color colour;
        try {
            colour = Color.decode(colourStr);
        } catch (NumberFormatException _) {
            System.out.println("Failed to parse output typeface colour");
            return false;
        }
        System.out.print("Output character set: ");
        String characters;
        try {
            characters = commandLine.nextLine();
        } catch (NoSuchElementException | IllegalStateException _) {
            System.out.println("No user input available");
            return false;
        }
        FontRenderContext renderContext = new FontRenderContext(null, true, true);
        Glyph[] glyphs = new Glyph[characters.length()];
        BufferedImage[] glyphImages = new BufferedImage[glyphs.length];
        for (int i = 0; i < characters.length(); i++) {
            String character = String.valueOf(characters.charAt(i));
            GlyphVector glyphVector = inputFont.createGlyphVector(renderContext, character);
            Rectangle2D glyph2DBounds = glyphVector.getGlyphMetrics(0).getBounds2D();
            Rectangle glyphPixelBounds = glyphVector.getPixelBounds(renderContext, 0, 0);
            glyphs[i] = new Glyph();
            if (!glyphs[i].initialize(i, Vector.Cartesian((int)glyphPixelBounds.getWidth(),
                            (int)glyphPixelBounds.getHeight()),
                    Vector.Cartesian((float)Math.ceil(glyphVector.getGlyphMetrics(0).getAdvanceX()),
                            (float)Math.ceil(glyphPixelBounds.getHeight())),
                    Vector.Cartesian((float)glyph2DBounds.getX(), (float)-Math.ceil(glyphPixelBounds.getMaxY())))) {
                return false;
            }
            glyphImages[i] = new BufferedImage(Math.max(glyphPixelBounds.width, 1),
                    Math.max(glyphPixelBounds.height, 1), BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = glyphImages[i].createGraphics();
            graphics.setColor(colour);
            graphics.drawGlyphVector(glyphVector, -glyphPixelBounds.x, -glyphPixelBounds.y);
            graphics.dispose();
        }
        int animationFrameWidth = 0;
        int animationFrameHeight = 0;
        for (int i = 0; i < characters.length(); i++) {
            if (animationFrameWidth < glyphImages[i].getWidth()) {
                animationFrameWidth = glyphImages[i].getWidth();
            }
            if (animationFrameHeight < glyphImages[i].getHeight()) {
                animationFrameHeight = glyphImages[i].getHeight();
            }
        }
        BufferedImage animationImage = new BufferedImage(animationFrameWidth * characters.length(),
                animationFrameHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = animationImage.createGraphics();
        for (int i = 0; i < characters.length(); i++) {
            graphics.drawImage(glyphImages[i], i * animationFrameWidth,
                    animationFrameHeight - glyphImages[i].getHeight(), null);
        }
        graphics.dispose();
        Colour[] animationColours = new Colour[animationImage.getWidth() * animationImage.getHeight()];
        int colourIndex = 0;
        for (int y = animationImage.getHeight() - 1; y >= 0; y--) {
            for (int x = 0; x < animationImage.getWidth(); x++) {
                int ARGB = animationImage.getRGB(x, y);
                int red = (ARGB >> 16) & 0xFF;
                int green = (ARGB >> 8) & 0xFF;
                int blue = ARGB & 0xFF;
                int alpha = (ARGB >> 24) & 0xFF;
                animationColours[colourIndex] = Colour.Channels(red, green, blue, alpha);
                colourIndex++;
            }
        }
        Animation animation = new Animation();
        if (!animation.initialize(0, Vector.Cartesian(characters.length(), 1),
                Vector.Cartesian(animationFrameWidth, animationFrameHeight), characters.length(), animationColours)) {
            System.out.println("Failed to initialize typeface animation");
            return false;
        }
        byte[] animationData = App.Assets.serializeAnimation(animation);
        Typeface typeface = new Typeface();
        if (!typeface.initialize(characters, glyphs, animationData)) {
            System.out.println("Failed to initialize typeface");
            return false;
        }
        typeface.setAnimationFilePath("-");
        System.out.println("Generated typeface: " + typeface);
        System.out.print("Output file path: ");
        String outputFilePath;
        try {
            outputFilePath = commandLine.nextLine();
        } catch (NoSuchElementException | IllegalStateException _) {
            System.out.println("No user input available");
            return false;
        }
        if (!App.Assets.writeTypeface(typeface, outputFilePath)) {
            System.out.println("Failed to write typeface");
            return false;
        }
        typeface.destroy();
        return true;
    }

}
