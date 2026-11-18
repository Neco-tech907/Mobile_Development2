package ru.mirea.ivanovrr.lapka.data.repository;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.util.Log;

import org.tensorflow.lite.DataType;
import org.tensorflow.lite.Interpreter;
import org.tensorflow.lite.Tensor;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import ru.mirea.ivanovrr.lapka.data.recognition.BreedNames;
import ru.mirea.ivanovrr.lapka.domain.models.RecognitionResult;
import ru.mirea.ivanovrr.lapka.domain.repository.BreedRecognitionRepository;

/**
 * MobileNet v1 224, квантованная модель ImageNet.
 * Берёт лучший класс. Если это собака или кошка — возвращает русское имя и до 2 похожих вариантов.
 */
public class BreedRecognitionRepositoryImpl implements BreedRecognitionRepository {

    private static final String TAG = "BreedRecognition";
    private static final String MODEL_ASSET = "mobilenet_v1.tflite";
    private static final String LABELS_ASSET = "labels.txt";
    private static final int IMAGE_SIZE = 224;
    private static final float ALT_MIN_CONFIDENCE = 0.08f;

    private final Context context;
    private Interpreter interpreter;
    private List<String> labels;

    public BreedRecognitionRepositoryImpl(Context context) {
        this.context = context.getApplicationContext();
    }

    @Override
    public synchronized RecognitionResult recognize(String photoUri) {
        if (photoUri == null || photoUri.trim().isEmpty()) {
            return null;
        }
        Bitmap source = null;
        Bitmap scaled = null;
        try {
            ensureReady();
            source = decode(photoUri.trim());
            if (source == null) {
                Log.w(TAG, "photo did not decode: " + photoUri);
                return null;
            }
            scaled = source.getWidth() == IMAGE_SIZE && source.getHeight() == IMAGE_SIZE
                    ? source
                    : Bitmap.createScaledBitmap(source, IMAGE_SIZE, IMAGE_SIZE, true);
            Tensor inputTensor = interpreter.getInputTensor(0);
            DataType inputType = inputTensor.dataType();
            if (inputType != DataType.UINT8 && inputType != DataType.FLOAT32) {
                Log.e(TAG, "unsupported input " + inputType);
                return null;
            }
            ByteBuffer input = toInput(scaled, inputType);
            float[] scores = runInference(input);
            int labelShift = labels.size() == scores.length - 1 ? 1 : 0;

            Top[] top = topK(scores, 5);
            if (top.length == 0) {
                return null;
            }
            String bestLabel = labelAt(top[0].index - labelShift);
            Log.i(TAG, "top=" + bestLabel + " score=" + top[0].score);
            if (!BreedNames.isPet(bestLabel)) {
                return null;
            }
            String mainRussian = BreedNames.russian(bestLabel);
            List<RecognitionResult> alternatives = new ArrayList<>();
            for (int i = 1; i < top.length && alternatives.size() < 2; i++) {
                if (top[i].score < ALT_MIN_CONFIDENCE) {
                    continue;
                }
                String altLabel = labelAt(top[i].index - labelShift);
                if (BreedNames.isPet(altLabel)) {
                    String altRussian = BreedNames.russian(altLabel);
                    if (!altRussian.equalsIgnoreCase(mainRussian)) {
                        alternatives.add(new RecognitionResult(altRussian, top[i].score));
                    }
                }
            }
            return new RecognitionResult(mainRussian, top[0].score, alternatives);
        } catch (Throwable error) {
            Log.e(TAG, "recognize failed", error);
            return null;
        } finally {
            if (scaled != null && scaled != source) {
                scaled.recycle();
            }
            if (source != null) {
                source.recycle();
            }
        }
    }

    private String labelAt(int index) {
        if (index < 0 || index >= labels.size()) {
            return null;
        }
        return labels.get(index);
    }

    private void ensureReady() throws IOException {
        if (labels == null) {
            labels = readLabels();
        }
        if (interpreter != null) {
            return;
        }
        Interpreter.Options options = new Interpreter.Options();
        options.setNumThreads(4);
        interpreter = new Interpreter(modelFile(), options);
    }

    private File modelFile() throws IOException {
        File file = new File(context.getFilesDir(), MODEL_ASSET);
        if (file.isFile() && file.length() > 1_000_000L) {
            return file;
        }
        try (InputStream in = context.getAssets().open(MODEL_ASSET);
             FileOutputStream out = new FileOutputStream(file)) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) >= 0) {
                out.write(buffer, 0, read);
            }
        }
        return file;
    }

    private List<String> readLabels() throws IOException {
        List<String> list = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                context.getAssets().open(LABELS_ASSET), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    list.add(trimmed);
                }
            }
        }
        return list;
    }

    private Bitmap decode(String path) throws IOException {
        File file = new File(path);
        if (!file.isFile()) {
            return null;
        }
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);
        int sample = 1;
        int maxSide = Math.max(bounds.outWidth, bounds.outHeight);
        while (maxSide / sample > 1024) {
            sample *= 2;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sample;
        Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath(), options);
        if (bitmap == null) {
            return null;
        }
        return rotate(bitmap, file.getAbsolutePath());
    }

    private Bitmap rotate(Bitmap bitmap, String path) throws IOException {
        ExifInterface exif = new ExifInterface(path);
        int orientation = exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
        int degrees;
        switch (orientation) {
            case ExifInterface.ORIENTATION_ROTATE_90:
                degrees = 90;
                break;
            case ExifInterface.ORIENTATION_ROTATE_180:
                degrees = 180;
                break;
            case ExifInterface.ORIENTATION_ROTATE_270:
                degrees = 270;
                break;
            default:
                return bitmap;
        }
        Matrix matrix = new Matrix();
        matrix.postRotate(degrees);
        Bitmap rotated = Bitmap.createBitmap(
                bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
        if (rotated != bitmap) {
            bitmap.recycle();
        }
        return rotated;
    }

    private ByteBuffer toInput(Bitmap bitmap, DataType type) {
        int bytesPerChannel = type == DataType.FLOAT32 ? 4 : 1;
        ByteBuffer buffer = ByteBuffer.allocateDirect(IMAGE_SIZE * IMAGE_SIZE * 3 * bytesPerChannel);
        buffer.order(ByteOrder.nativeOrder());
        int[] pixels = new int[IMAGE_SIZE * IMAGE_SIZE];
        bitmap.getPixels(pixels, 0, IMAGE_SIZE, 0, 0, IMAGE_SIZE, IMAGE_SIZE);
        for (int pixel : pixels) {
            int red = (pixel >> 16) & 0xFF;
            int green = (pixel >> 8) & 0xFF;
            int blue = pixel & 0xFF;
            if (type == DataType.FLOAT32) {
                buffer.putFloat((red - 127.5f) / 127.5f);
                buffer.putFloat((green - 127.5f) / 127.5f);
                buffer.putFloat((blue - 127.5f) / 127.5f);
            } else {
                buffer.put((byte) red);
                buffer.put((byte) green);
                buffer.put((byte) blue);
            }
        }
        buffer.rewind();
        return buffer;
    }

    private float[] runInference(ByteBuffer input) {
        Tensor tensor = interpreter.getOutputTensor(0);
        int classes = tensor.numElements();
        if (tensor.dataType() != DataType.FLOAT32 && tensor.dataType() != DataType.UINT8) {
            throw new IllegalStateException("unsupported output " + tensor.dataType());
        }
        float[] scores = new float[classes];
        if (tensor.dataType() == DataType.FLOAT32) {
            ByteBuffer output = ByteBuffer.allocateDirect(classes * 4);
            output.order(ByteOrder.nativeOrder());
            interpreter.run(input, output);
            output.rewind();
            for (int i = 0; i < classes; i++) {
                scores[i] = output.getFloat();
            }
            return scores;
        }
        ByteBuffer output = ByteBuffer.allocateDirect(classes);
        output.order(ByteOrder.nativeOrder());
        interpreter.run(input, output);
        output.rewind();
        float scale = tensor.quantizationParams().getScale();
        if (scale == 0f) {
            scale = 1f / 255f;
        }
        int zeroPoint = tensor.quantizationParams().getZeroPoint();
        for (int i = 0; i < classes; i++) {
            scores[i] = ((output.get() & 0xFF) - zeroPoint) * scale;
        }
        return scores;
    }

    private Top[] topK(float[] scores, int k) {
        int count = Math.min(k, scores.length);
        Top[] best = new Top[count];
        Arrays.fill(best, new Top(-1, -1f));
        for (int i = 0; i < scores.length; i++) {
            float score = scores[i];
            if (score <= best[count - 1].score) {
                continue;
            }
            int pos = count - 1;
            while (pos > 0 && score > best[pos - 1].score) {
                best[pos] = best[pos - 1];
                pos--;
            }
            best[pos] = new Top(i, score);
        }
        return best;
    }

    private static final class Top {
        final int index;
        final float score;

        Top(int index, float score) {
            this.index = index;
            this.score = score;
        }
    }
}
