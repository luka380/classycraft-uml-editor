package ClassyCrafT.gui.swing.controller.Serializers;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.awt.*;
import java.io.IOException;

public class ColorSerializer extends StdSerializer<Color> {

    public ColorSerializer() {
        this(Color.class);
    }

    protected ColorSerializer(Class<Color> t) {
        super(t);
    }

    @Override
    public void serialize(Color paint, JsonGenerator jsonGenerator, SerializerProvider serializerProvider) throws IOException {
        jsonGenerator.writeStartObject();
        jsonGenerator.writeNumberField("red", paint.getRed());
        jsonGenerator.writeNumberField("green", paint.getGreen());
        jsonGenerator.writeNumberField("blue", paint.getBlue());
        jsonGenerator.writeEndObject();
    }
}
