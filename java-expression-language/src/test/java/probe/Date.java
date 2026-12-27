package probe;

/** An unusable candidate before java.util.Date in the package search (CORE-D-126). */
public class Date {
	private static final Object LIBRARY = incompatibleLibrary();

	private static Object incompatibleLibrary() {
		throw new UnsupportedClassVersionError("probe/Library");
	}
}
