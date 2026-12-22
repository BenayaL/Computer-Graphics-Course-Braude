package your_code;

import java.nio.IntBuffer;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import app_interface.DisplayTypeEnum;
import app_interface.ExerciseEnum;
import app_interface.IntBufferWrapper;
import app_interface.ProjectionTypeEnum;

public class WorldModel {

	// type of rendering
	public ProjectionTypeEnum projectionType;
	public DisplayTypeEnum displayType;
	public boolean displayNormals;
	public YourSelectionEnum yourSelection;
	
	// camera location parameters
	public Vector3f cameraPos = new Vector3f();
	public Vector3f cameraLookAtCenter = new Vector3f();
	public Vector3f cameraUp = new Vector3f();
	public float horizontalFOV;

	// transformation parameters
	public float modelScale;

	// lighting parameters
	public float lighting_Diffuse;
	public float lighting_Specular;
	public float lighting_Ambient;
	public float lighting_sHininess;
	public Vector3f lightPositionWorldCoordinates = new Vector3f();
	
	public ExerciseEnum exercise;

	private int imageWidth;
	private int imageHeight;

	private ObjectModel object1;
	
	float zBuffer[][];
	
	private int counter = 0;
	
	ErrorLogger errorLogger;
	
	public WorldModel(int imageWidth, int imageHeight, ErrorLogger errorLogger) {
		this.imageWidth  = imageWidth;
		this.imageHeight = imageHeight;
		this.zBuffer = new float[imageWidth][imageHeight];
		this.errorLogger = errorLogger;
	}


	public boolean load(String fileName) {
		object1 = new ObjectModel(this, imageWidth, imageHeight);
		return object1.load(fileName);
	}
	
	public boolean modelHasTexture() {
		return object1.objectHasTexture();
	}
	

	
	public void render(IntBufferWrapper intBufferWrapper) {
		counter += 1;
		intBufferWrapper.imageClear();
		clearZbuffer();
		object1.initTransfomations();
		float y = 0, x = 0, z = 0;
		if (exercise.ordinal() == ExerciseEnum.EX_3_1_Object_transformation___translation.ordinal()) {
			double theta = Math.random() * (2 * Math.PI);
			float tx = 2 * (float) Math.cos(theta);
			float ty = 2 * (float) Math.sin(theta);
			x += tx;
			y += ty;
			Matrix4f T = new Matrix4f().translate(x, y, z);
			object1.setModelM(T);
		}

		if (exercise.ordinal() == ExerciseEnum.EX_3_2_Object_transformation___scale.ordinal()) {
			double theta = counter * (2 * Math.PI / 60);
			float s = (float) (1 + 0.1 * Math.cos(theta));
			Matrix4f S = new Matrix4f().scale(s, s, s);
			object1.setModelM(S);
		}

		if (exercise.ordinal() == ExerciseEnum.EX_3_3_Object_transformation___4_objects.ordinal()) {
			// Bottom left
			Matrix4f M1 = new Matrix4f().translate(0, 0, 0).scale(0.5f);
			object1.setModelM(M1);
			object1.render(intBufferWrapper);
			// Bottom right
			Matrix4f M2 = new Matrix4f().translate(300, 0, 0).scale(0.5f);
			object1.setModelM(M2);
			object1.render(intBufferWrapper);
			// Top left
			Matrix4f M3 = new Matrix4f().translate(0, 300, 0).scale(0.5f);
			object1.setModelM(M3);
			object1.render(intBufferWrapper);
			// Top right
			Matrix4f M4 = new Matrix4f().translate(300, 300, 0).scale(0.5f);
			object1.setModelM(M4);
		}

		if (projectionType == ProjectionTypeEnum.ORTHOGRAPHIC) {
			Matrix4f projectionM = new Matrix4f().ortho(-1.5f, 1.5f, -1.5f, 1.5f, 0f, 100f);
			object1.setProjectionM(projectionM);
		}
		// Create a viewport matrix covering the entire window
		Matrix4f viewportM = YoursUtilities.createViewportMatrix(0f, 0f, imageWidth, imageHeight);
		// Set the viewport matrix of the object
		object1.setViewportM(viewportM);
		// Create the view matrix based on the camera position
		Matrix4f lookAtM = new Matrix4f().lookAt(cameraPos, cameraLookAtCenter, cameraUp);
		// Update the object's view matrix
		object1.setLookatM(lookAtM);

		if (projectionType == ProjectionTypeEnum.PERSPECTIVE) {

		}

		object1.render(intBufferWrapper);
	}
	
	private void clearZbuffer() {
		for(int i=0; i<imageHeight; i++)
			for(int j=0; j<imageWidth; j++)
				zBuffer[i][j] = 1;
	}	
}
