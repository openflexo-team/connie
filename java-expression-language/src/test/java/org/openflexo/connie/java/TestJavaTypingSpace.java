package org.openflexo.connie.java;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Type;
import java.util.List;

import org.junit.Test;
import org.openflexo.connie.type.UnresolvedType;

/** CORE-D-126. Class literals do not trigger initialization, Class.forName does. */
public class TestJavaTypingSpace {

	public static class Broken {
		static final Object LIBRARY = missingLibrary();
	}

	private static Object missingLibrary() {
		throw new NoClassDefFoundError("probe/MissingLibrary");
	}

	public static class OtherError {
		static final Object VALUE = fail();

		private static Object fail() {
			throw new AssertionError("unrelated");
		}
	}

	private static void assertUnresolved(String name, Type type) {
		assertTrue(type instanceof UnresolvedType);
		assertEquals(name, ((UnresolvedType) type).getUnresolvedTypeName());
	}

	@Test
	public void qualifiedNameAndSubsequentLookups() {
		JavaTypingSpace space = new JavaTypingSpace();
		String name = Broken.class.getName();
		assertUnresolved(name, space.resolveType(name));
		assertUnresolved(name, space.resolveType(name));
		assertUnresolved("probe.Absent", space.resolveType("probe.Absent"));
		assertSame(String.class, space.resolveType("String"));
		assertSame(List.class, space.resolveType("List"));
		assertSame(java.io.File.class, space.resolveType("java.io.File"));
		space.importType(java.io.File.class);
		assertSame(java.io.File.class, space.resolveType("File"));
	}

	@Test
	public void brokenClassInAnImportedPackage() {
		Package broken = probe.Date.class.getPackage();
		JavaTypingSpace space = new JavaTypingSpace(List.of(broken));
		assertUnresolved("Date", space.resolveType("Date"));
		space.importType(java.sql.Date.class);
		assertSame(java.sql.Date.class, space.resolveType("Date"));

		JavaTypingSpace withFallback = new JavaTypingSpace(List.of(broken, java.util.Date.class.getPackage()));
		assertSame(java.util.Date.class, withFallback.resolveType("Date"));
	}

	@Test
	public void unrelatedErrorsPropagate() {
		assertThrows(AssertionError.class, () -> new JavaTypingSpace().resolveType(OtherError.class.getName()));
	}
}
