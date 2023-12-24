package ClassyCrafT.gui.swing.controller.Serializers;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.awt.*;
import java.io.IOException;

public class PaintSerializer extends StdSerializer<Color> {

    public PaintSerializer() {
        this(null);
    }

    protected PaintSerializer(Class<Color> t) {
        super(t);
    }

    @Override
    public void serialize(Color paint, JsonGenerator jsonGenerator, SerializerProvider serializerProvider) throws IOException {
        jsonGenerator.writeStartObject();
        jsonGenerator.writeStringField("paint", String.valueOf(paint.getRGB()));
        jsonGenerator.writeEndObject();
    }
}
