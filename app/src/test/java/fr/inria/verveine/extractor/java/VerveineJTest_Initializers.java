package fr.inria.verveine.extractor.java;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.Collection;
import java.util.function.Predicate;

import org.junit.Test;
import org.moosetechnology.model.famix.famixjavaentities.Attribute;
import org.moosetechnology.model.famix.famixjavaentities.Class;
import org.moosetechnology.model.famix.famixjavaentities.Initializer;
import org.moosetechnology.model.famix.famixjavaentities.Method;
import org.moosetechnology.model.famix.famixjavaentities.PrimitiveType;
import org.moosetechnology.model.famix.famixjavaentities.Type;
import org.moosetechnology.model.famix.famixtraits.TMethod;

public class VerveineJTest_Initializers extends VerveineJTestAbstract {

   	private void parse(String path) {
   		parse(new String[] {path});
	}

	private void parse(String[] args) {
		parser = new VerveineJParser();
        repo = parser.getFamixRepo();
		parser.configure( args);
        parser.parse();
	}

    @Test
    public void testImplicitGenericInitializer() {
    	parse("src/test/resources/initializers/ImplicitGenericConstructor.java");
    	
        Collection<Initializer> initializers = entitiesOfType(Initializer.class);
        assertEquals(1, initializers.size());
    }

    @Test
    public void testCreatedInitializerIsInRepository() {
        parser = new VerveineJParser();
        repo = parser.getFamixRepo();
        EntityDictionary dico = new EntityDictionary(repo);
        Class owner = new Class();
        owner.setName("ClassWithInitializer");
        repo.add(owner);

        Initializer initializer = dico.ensureFamixInitializer(owner, false, false);

        assertTrue(repo.getElements().contains(initializer));
    }

    @Test
    public void testStaticInitializationBlock() {
    	parse("src/test/resources/initializers");

        Collection<Initializer> initializers = entitiesOfType(Initializer.class);

        Predicate<Initializer> predicate = initializer -> initializer.getIsInitializationBlock() && initializer.getIsClassSide();

        assertTrue(initializers.stream().anyMatch(predicate));
        Collection<Initializer> staticBlocks = initializers.stream().filter(predicate).toList();

        assertEquals(1, staticBlocks.size());

        assertEquals("ClassWithInitializers", ((Class)staticBlocks.iterator().next().getParentType()).getName());
    }


    @Test
    public void testClassWithInnerClass() {
    	parse("src/test/resources/initializers");
    	
        Class classWithInnerClass = detectFamixElement(Class.class, "ClassWithInnerClass");
        assertNotNull(classWithInnerClass);

        assertEquals(1, classWithInnerClass.getMethods().size());

        var initializer = firstElt(classWithInnerClass.getMethods());
        assertNotNull(initializer);
        assertEquals(Initializer.class, initializer.getClass());

        assertEquals(1, initializer.getAccesses().size());
        var foundAttribute = firstElt(firstElt(initializer.getAccesses()).getCandidates());

        assertEquals(firstElt(classWithInnerClass.getAttributes()), foundAttribute);
        assertEquals(classWithInnerClass.getTypes().iterator().next(), ((Attribute)foundAttribute).getDeclaredType());
    }

    @Test
    public void testInnerClass() {
    	parse("src/test/resources/initializers");
    	
        Class innerClass = detectFamixElement(Class.class, "_Anonymous(InnerClass)");
        assertNotNull(innerClass);

        assertEquals(2, innerClass.getMethods().size()); // Constructor + <Initializer>

        var initializer = innerClass.getMethods().stream()
                .map(tMethod -> (Method)tMethod)
                .filter(method -> !method.getIsConstructor())
                .findFirst().orElse(null);
        assertNotNull(initializer);
        assertEquals(Initializer.class, initializer.getClass());

        assertEquals(1, initializer.getAccesses().size());
        var foundAttribute = firstElt(firstElt(initializer.getAccesses()).getCandidates());
        assertEquals(firstElt(innerClass.getAttributes()), foundAttribute);
    }
    
    @Test
    public void testInitializerOfClassUsedInStaticInitializer() {
    	parse(new String[] {
        		"src/test/resources/initializers/MyClassUserInInitializer.java",
        		"src/test/resources/initializers/MyClass.java"
        		});
        
        PrimitiveType voidType = detectFamixElement(PrimitiveType.class, "void");
        Initializer initializer = (Initializer)detectFamixElement(Class.class, "MyClass").getMethods().iterator().next();
        assertEquals(voidType, initializer.getTyping().getDeclaredType());
    }
    
    @Test
    public void testNotConfusingConstructorsWhenParsingInitializerFirst() {
    	parse(new String[] {
        		"src/test/resources/initializers/MyClassUserInInitializer.java",
        		"src/test/resources/initializers/MyClassUser.java",
        		"src/test/resources/initializers/MyClass.java"
        		});
        
        Collection<TMethod> methods = detectFamixElement(Class.class, "MyClass").getMethods();
        
        Initializer firstConstructor = (Initializer) methods.stream().filter(m -> m.getNumberOfParameters().equals(0)).findFirst().get();
        Initializer secondConstructor = (Initializer) methods.stream().filter(m -> m.getNumberOfParameters().equals(1)).findFirst().get();
        
        assertEquals(1, firstConstructor.getIncomingInvocations().size());
        assertEquals(1, secondConstructor.getIncomingInvocations().size());
    }
    
    @Test
    public void testNotConfusingConstructorsWhenParsingInitializerFirst2() {
    	parse(new String[] {
        		"src/test/resources/initializers/MyClassUserInInitializer.java",
        		"src/test/resources/initializers/MyClass.java",
        		"src/test/resources/initializers/MyClassUser.java"
        		});
        
        Collection<TMethod> methods = detectFamixElement(Class.class, "MyClass").getMethods();
        
        Initializer firstConstructor = (Initializer) methods.stream().filter(m -> m.getNumberOfParameters().equals(0)).findFirst().get();
        Initializer secondConstructor = (Initializer) methods.stream().filter(m -> m.getNumberOfParameters().equals(1)).findFirst().get();
        
        assertEquals(1, firstConstructor.getIncomingInvocations().size());
        assertEquals(1, secondConstructor.getIncomingInvocations().size());
    }
    
    @Test
    public void testNotConfusingConstructorsWhenParsingInitializerFirst3() {
    	parse(new String[] {
        		"src/test/resources/initializers/MyClassUser.java",
        		"src/test/resources/initializers/MyClass.java",
        		"src/test/resources/initializers/MyClassUserInInitializer.java"
        		});
        
        Collection<TMethod> methods = detectFamixElement(Class.class, "MyClass").getMethods();
        
        Initializer firstConstructor = (Initializer) methods.stream().filter(m -> m.getNumberOfParameters().equals(0)).findFirst().get();
        Initializer secondConstructor = (Initializer) methods.stream().filter(m -> m.getNumberOfParameters().equals(1)).findFirst().get();
        
        assertEquals(1, firstConstructor.getIncomingInvocations().size());
        assertEquals(1, secondConstructor.getIncomingInvocations().size());
    }
    
    @Test
    public void testNotConfusingConstructorsWhenParsingInitializerSecond() {
    	parse(new String[] {
        		"src/test/resources/initializers/MyClassUser.java",
        		"src/test/resources/initializers/MyClassUserInInitializer.java",
        		"src/test/resources/initializers/MyClass.java"
        		});

        Collection<TMethod> methods = detectFamixElement(Class.class, "MyClass").getMethods();

        Initializer firstConstructor = (Initializer) methods.stream().filter(m -> m.getNumberOfParameters().equals(0)).findFirst().get();
        Initializer secondConstructor = (Initializer) methods.stream().filter(m -> m.getNumberOfParameters().equals(1)).findFirst().get();
        
        assertEquals(1, firstConstructor.getIncomingInvocations().size());
        assertEquals(1, secondConstructor.getIncomingInvocations().size());
    }
    
    @Test
    public void testNotConfusingConstructorsWhenParsingDeclarationThenInitializerFirst() {
    	parse(new String[] {
    			"src/test/resources/initializers/MyClass.java",
        		"src/test/resources/initializers/MyClassUserInInitializer.java",
        		"src/test/resources/initializers/MyClassUser.java"
        		});
        
        Collection<TMethod> methods = detectFamixElement(Class.class, "MyClass").getMethods();
        
        Initializer firstConstructor = (Initializer) methods.stream().filter(m -> m.getNumberOfParameters().equals(0)).findFirst().get();
        Initializer secondConstructor = (Initializer) methods.stream().filter(m -> m.getNumberOfParameters().equals(1)).findFirst().get();
        
        assertEquals(1, firstConstructor.getIncomingInvocations().size());
        assertEquals(1, secondConstructor.getIncomingInvocations().size());
    }
    
    @Test
    public void testNotConfusingConstructorsWhenParsingDeclarationThenInitializerSecond() {
    	parse(new String[] {
    			"src/test/resources/initializers/MyClass.java",
        		"src/test/resources/initializers/MyClassUser.java",
        		"src/test/resources/initializers/MyClassUserInInitializer.java"
        		});

        Collection<TMethod> methods = detectFamixElement(Class.class, "MyClass").getMethods();

        Initializer firstConstructor = (Initializer) methods.stream().filter(m -> m.getNumberOfParameters().equals(0)).findFirst().get();
        Initializer secondConstructor = (Initializer) methods.stream().filter(m -> m.getNumberOfParameters().equals(1)).findFirst().get();
        
        assertEquals(1, firstConstructor.getIncomingInvocations().size());
        assertEquals(1, secondConstructor.getIncomingInvocations().size());
    }
    
    @Test
    public void testNotDoubleInitializerBecauseOfCommentVisitor() {
    	parse(new String[] {
    			"src/test/resources/initializers/ClassWithStaticInitializer.java"});

        Collection<Initializer> initializers = entitiesOfType(Initializer.class);
        
        for (Initializer initializer : initializers) {
			assertNotNull(initializer.getParentType());
		}

    }
}
