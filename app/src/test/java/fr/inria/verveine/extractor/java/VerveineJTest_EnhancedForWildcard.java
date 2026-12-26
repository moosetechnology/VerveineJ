package fr.inria.verveine.extractor.java;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;

import java.util.Collection;

import org.junit.Before;
import org.junit.Test;
import org.moosetechnology.model.famix.famixjavaentities.Access;
import org.moosetechnology.model.famix.famixjavaentities.LocalVariable;
import org.moosetechnology.model.famix.famixjavaentities.Method;
import org.moosetechnology.model.famix.famixtraits.TAccess;
import org.moosetechnology.model.famix.famixtraits.TInvocation;
import org.moosetechnology.model.famix.famixtraits.TLocalVariable;
import org.moosetechnology.model.famix.famixtraits.TNamedEntity;

public class VerveineJTest_EnhancedForWildcard extends VerveineJTestAbstract {

    @Before
    public void setUp() throws Exception {
        parser = new VerveineJParser();
        repo = parser.getFamixRepo();
        parser.configure(new String[] {
                "-alllocals",
                "src/test/resources/enhanced_for_wildcard/Zoo.java"
        });
        parser.parse();
        parser.exportModel();
    }

    @Test
    public void testListLoopVariableReceivesAccess() {
        assertLoopVariableAccess("allSpeak", "a", "speak", "Animal");
    }

    @Test
    public void testExtendsWildcardLoopVariableReceivesAccess() {
        assertLoopVariableAccess("someSpeak", "a", "speak", "Animal");
    }

    @Test
    public void testSuperAndUnboundedWildcardLoopVariablesReceiveAccess() {
        assertLoopVariableAccess("someSuperToString", "o", "toString", "Object");
        assertLoopVariableAccess("anyToString", "o", "toString", "Object");
    }

    private void assertLoopVariableAccess(String methodName, String variableName,
                                          String invokedMethodName, String expectedOwnerName) {
        Method method = detectFamixElement(Method.class, methodName);
        assertNotNull("Missing method " + methodName, method);

        LocalVariable loopVariable = null;
        for (TLocalVariable candidate : method.getLocalVariables()) {
            if (variableName.equals(candidate.getName())) {
                loopVariable = (LocalVariable) candidate;
                break;
            }
        }
        assertNotNull("Missing loop variable " + variableName + " in " + methodName, loopVariable);

        Collection<TAccess> incomingAccesses = loopVariable.getIncomingAccesses();
        assertEquals("Loop variable " + variableName + " in " + methodName + " should have one incoming access",
                1, incomingAccesses.size());
        assertSame(method, ((Access) firstElt(incomingAccesses)).getAccessor());

        assertEquals("Method " + methodName + " should invoke " + invokedMethodName + " once",
                1, method.getOutgoingInvocations().size());
        TInvocation invocation = firstElt(method.getOutgoingInvocations());
        assertSame("Invocation in " + methodName + " should use " + variableName + " as receiver",
                loopVariable, invocation.getReceiver());

        Method invoked = (Method) firstElt(invocation.getCandidates());
        assertNotNull(invoked);
        assertEquals(invokedMethodName, invoked.getName());
        assertNotNull("Invoked method should have an owner", invoked.getParentType());
        assertEquals(expectedOwnerName, ((TNamedEntity) invoked.getParentType()).getName());
    }
}
