package com.trivago.cluecumber.engine.json.pojo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class StepTest {

    private Step step;

    @BeforeEach
    public void setup() {
        step = mock(Step.class);
        when(step.returnNameWithArguments()).thenCallRealMethod();
        when(step.returnNameWithArgumentPlaceholders()).thenCallRealMethod();
        when(step.getUrlFriendlyName()).thenCallRealMethod();
    }

    @Test
    public void returnNameWithArgumentsEmptyTest() {
        List<Argument> arguments = new ArrayList<>();
        when(step.getArguments()).thenReturn(arguments);
        when(step.getName()).thenReturn("");
        assertEquals(step.returnNameWithArguments(), "");
    }

    @Test
    public void returnNameWithArgumentsNoArgumentsTest() {
        when(step.getName()).thenReturn("some name");
        assertEquals(step.returnNameWithArguments(), "some name");
    }

    @Test
    public void returnNameWithArguments() {
        when(step.getName()).thenReturn("This is a name with an argument inside.");
        Result result = mock(Result.class);
        List<Argument> arguments = new ArrayList<>();
        Argument argument = new Argument();
        argument.setVal("argument");
        arguments.add(argument);
        when(step.getArguments()).thenReturn(arguments);
        step.setResult(result);
        assertEquals(step.returnNameWithArguments(), "This is a name with an <span class=\"parameter\">argument</span> inside.");
    }

    @Test
    public void totalDurationTest() {
        Step step = new Step();

        List<com.trivago.cluecumber.engine.json.pojo.ResultMatch> beforeSteps = new ArrayList<>();
        com.trivago.cluecumber.engine.json.pojo.ResultMatch before = new com.trivago.cluecumber.engine.json.pojo.ResultMatch();
        Result beforeResult = new Result();
        beforeResult.setDuration(1000000000L);
        before.setResult(beforeResult);
        beforeSteps.add(before);
        step.setBefore(beforeSteps);

        Result stepResult = new Result();
        stepResult.setDuration(5000000000L);
        step.setResult(stepResult);

        List<com.trivago.cluecumber.engine.json.pojo.ResultMatch> afterSteps = new ArrayList<>();
        com.trivago.cluecumber.engine.json.pojo.ResultMatch after = new com.trivago.cluecumber.engine.json.pojo.ResultMatch();
        Result afterResult = new Result();
        afterResult.setDuration(2000000000L);
        after.setResult(afterResult);
        afterSteps.add(after);
        step.setAfter(afterSteps);

        assertEquals(step.getTotalDuration(), 8000000000L);
        assertEquals(step.returnTotalDurationString(), "0m 08s 000ms");
    }

    @Test
    public void returnNameWithArgumentPlaceholdersTest() {
        when(step.getName()).thenReturn("This is a name with an argument inside.");
        Result result = mock(Result.class);
        List<Argument> arguments = new ArrayList<>();
        Argument argument = new Argument();
        argument.setVal("argument");
        arguments.add(argument);
        when(step.getArguments()).thenReturn(arguments);
        Match match = mock(Match.class);
        when(match.getLocation()).thenReturn("location");
        when(step.getMatch()).thenReturn(match);
        step.setResult(result);
        assertEquals(step.returnNameWithArgumentPlaceholders(), "This is a name with an {} inside.");
    }

    @Test
    public void getUrlFriendlyNameTest() {
        when(step.getName()).thenReturn("This is a name with an argument inside.");
        String urlFriendlyName = step.getUrlFriendlyName();
        assertNotEquals(urlFriendlyName, "");
    }

    @Test
    public void stepsWithoutMatchLocationRemainDistinctTest() {
        Step step1 = new Step();
        step1.setName("def a = 1");

        Step step2 = new Step();
        step2.setName("def b = 2");

        assertEquals("def a = 1", step1.returnNameWithArgumentPlaceholders());
        assertEquals("def b = 2", step2.returnNameWithArgumentPlaceholders());
        assertNotEquals(step1, step2);
    }

    @Test
    public void stepsWithSameNameAndDifferentLocationsAreNotEqualTest() {
        Step step1 = new Step();
        step1.setName("I click submit");
        Match match1 = new Match();
        match1.setLocation("com.example.StepsA.clickSubmit()");
        step1.setMatch(match1);

        Step step2 = new Step();
        step2.setName("I click submit");
        Match match2 = new Match();
        match2.setLocation("com.example.StepsB.clickSubmit()");
        step2.setMatch(match2);

        assertNotEquals(step1, step2);
    }

    @Test
    public void stepsWithSameLocationAndDifferentArgumentsAreEqualTest() {
        Step step1 = new Step();
        step1.setName("I have 5 apples");
        Match match1 = new Match();
        match1.setLocation("com.example.Steps.iHaveApples(int)");
        Argument arg1 = new Argument();
        arg1.setVal("5");
        match1.setArguments(List.of(arg1));
        step1.setMatch(match1);

        Step step2 = new Step();
        step2.setName("I have 10 apples");
        Match match2 = new Match();
        match2.setLocation("com.example.Steps.iHaveApples(int)");
        Argument arg2 = new Argument();
        arg2.setVal("10");
        match2.setArguments(List.of(arg2));
        step2.setMatch(match2);

        assertEquals("I have {} apples", step1.returnNameWithArgumentPlaceholders());
        assertEquals("I have {} apples", step2.returnNameWithArgumentPlaceholders());
        assertEquals(step1, step2);
        assertEquals(step1.hashCode(), step2.hashCode());
    }

    @Test
    public void stepsWithDelimiterOverlapAreNotEqualTest() {
        Step step1 = new Step();
        step1.setName("c");
        Match match1 = new Match();
        match1.setLocation("a_b");
        step1.setMatch(match1);

        Step step2 = new Step();
        step2.setName("b_c");
        Match match2 = new Match();
        match2.setLocation("a");
        step2.setMatch(match2);

        assertNotEquals(step1, step2);
    }
}