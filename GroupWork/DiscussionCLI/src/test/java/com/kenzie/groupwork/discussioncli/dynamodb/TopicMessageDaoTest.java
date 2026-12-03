package com.kenzie.groupwork.discussioncli.dynamodb;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedQueryList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.MockitoAnnotations.initMocks;

public class TopicMessageDaoTest {
    private TopicMessageDao topicMessageDao;

    @Mock
    private DynamoDBMapper mapper;

    @Mock
    private PaginatedQueryList<TopicMessage> queryResults;

    @BeforeEach
    private void setup() {
        initMocks(this);
        topicMessageDao = new TopicMessageDao(mapper);
    }

    @Test
    @SuppressWarnings("unchecked")
    void getMessagesForTopicName_queriesByTopicName() {
        // GIVEN
        String topicName = "group work";
        when(queryResults.toArray()).thenReturn(new Object[0]);
        when(mapper.query(eq(TopicMessage.class), any(DynamoDBQueryExpression.class))).thenReturn(queryResults);

        // WHEN
        topicMessageDao.getMessagesForTopicName(topicName);

        // THEN
        ArgumentCaptor<DynamoDBQueryExpression> captor = ArgumentCaptor.forClass(DynamoDBQueryExpression.class);
        verify(mapper).query(eq(TopicMessage.class), captor.capture());
        DynamoDBQueryExpression<TopicMessage> query = captor.getValue();
        assertEquals("topicName = :t", query.getKeyConditionExpression());
        assertEquals(topicName, query.getExpressionAttributeValues().get(":t").getS());
    }

    @Test
    @SuppressWarnings("unchecked")
    void getMessagesForTopicName_withMessagesInDynamoDb_returnsThem() {
        // GIVEN
        TopicMessage message = new TopicMessage();
        message.setTopicName("group work");
        message.setAuthor("kylegortych");
        message.setMessageContent("hello team");
        when(queryResults.toArray()).thenReturn(new Object[] {message});
        when(mapper.query(eq(TopicMessage.class), any(DynamoDBQueryExpression.class))).thenReturn(queryResults);

        // WHEN
        List<TopicMessage> result = topicMessageDao.getMessagesForTopicName("group work");

        // THEN
        assertEquals(1, result.size());
        assertEquals(message, result.get(0));
    }

    @Test
    @SuppressWarnings("unchecked")
    void getMessagesForTopicName_withNoMessages_returnsEmptyList() {
        // GIVEN
        when(queryResults.toArray()).thenReturn(new Object[0]);
        when(mapper.query(eq(TopicMessage.class), any(DynamoDBQueryExpression.class))).thenReturn(queryResults);

        // WHEN
        List<TopicMessage> result = topicMessageDao.getMessagesForTopicName("empty topic");

        // THEN
        assertTrue(result.isEmpty());
    }
}
