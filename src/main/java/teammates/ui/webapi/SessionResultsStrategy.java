package teammates.ui.webapi;

import java.util.UUID;

import teammates.common.datatransfer.FeedbackResultFetchType;
import teammates.ui.request.Intent;

/**
 * Strategy interface for handling session results operations.
 * Abstracts the differences between Datastore and SQL implementations.
 */
public interface SessionResultsStrategy {

    /**
     * Checks access control for session results retrieval.
     *
     * @param courseId the course ID
     * @param feedbackSessionName the feedback session name
     * @param intent the intent of the request
     * @param isPreviewResults whether this is a preview request
     * @throws UnauthorizedAccessException if access is not allowed
     */
    void checkSpecificAccessControl(String courseId, String feedbackSessionName,
            Intent intent, boolean isPreviewResults) throws UnauthorizedAccessException;

    /**
     * Executes the session results operation.
     *
     * @param courseId the course ID
     * @param feedbackSessionName the feedback session name
     * @param questionId the feedback question ID (Datastore) or null
     * @param questionUuid the feedback question UUID (SQL) or null
     * @param selectedSection the selected section
     * @param fetchType the fetch type
     * @param intent the intent of the request
     * @param isPreviewResults whether this is a preview request
     * @return the JSON result containing session results
     */
    JsonResult execute(String courseId, String feedbackSessionName, Object questionId,
            String selectedSection, FeedbackResultFetchType fetchType, Intent intent,
            boolean isPreviewResults);
}
