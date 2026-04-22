package teammates.ui.webapi;

import java.util.UUID;

import teammates.common.datatransfer.FeedbackResultFetchType;
import teammates.common.util.Const;
import teammates.common.util.StringHelper;
import teammates.ui.request.Intent;

/**
 * Gets feedback session results including statistics where necessary.
 */
public class GetSessionResultsAction extends BasicFeedbackSubmissionAction {

    @Override
    AuthType getMinAuthLevel() {
        return AuthType.PUBLIC;
    }

    @Override
    void checkSpecificAccessControl() throws UnauthorizedAccessException {
        String courseId = getNonNullRequestParamValue(Const.ParamsNames.COURSE_ID);
        String feedbackSessionName = getNonNullRequestParamValue(Const.ParamsNames.FEEDBACK_SESSION_NAME);
        Intent intent = Intent.valueOf(getNonNullRequestParamValue(Const.ParamsNames.INTENT));

        String previewAsPerson = getRequestParamValue(Const.ParamsNames.PREVIEWAS);
        boolean isPreviewResults = !StringHelper.isEmpty(previewAsPerson);

        SessionResultsStrategy strategy = getStrategy(courseId);
        strategy.checkSpecificAccessControl(courseId, feedbackSessionName, intent, isPreviewResults);
    }

    @Override
    public JsonResult execute() {
        String courseId = getNonNullRequestParamValue(Const.ParamsNames.COURSE_ID);
        String feedbackSessionName = getNonNullRequestParamValue(Const.ParamsNames.FEEDBACK_SESSION_NAME);

        // Allow additional filter by question ID and section name
        String questionId = getRequestParamValue(Const.ParamsNames.FEEDBACK_QUESTION_ID);
        String selectedSection = getRequestParamValue(Const.ParamsNames.FEEDBACK_RESULTS_GROUPBYSECTION);
        FeedbackResultFetchType fetchType = FeedbackResultFetchType.parseFetchType(
                getRequestParamValue(Const.ParamsNames.FEEDBACK_RESULTS_SECTION_BY_GIVER_RECEIVER));

        String previewAsPerson = getRequestParamValue(Const.ParamsNames.PREVIEWAS);
        boolean isPreviewResults = !StringHelper.isEmpty(previewAsPerson);

        Intent intent = Intent.valueOf(getNonNullRequestParamValue(Const.ParamsNames.INTENT));

        SessionResultsStrategy strategy = getStrategy(courseId);
        
        // Convert question ID based on storage system
        Object questionIdParam = null;
        if (questionId != null) {
            if (isCourseMigrated(courseId)) {
                questionIdParam = getUuidRequestParamValue(Const.ParamsNames.FEEDBACK_QUESTION_ID);
            } else {
                questionIdParam = questionId;
            }
        }

        return strategy.execute(courseId, feedbackSessionName, questionIdParam, selectedSection,
                fetchType, intent, isPreviewResults);
    }

    /**
     * Gets the appropriate strategy based on the course migration status.
     * 
     * @param courseId the course ID to check
     * @return the strategy for the course's storage system
     */
    private SessionResultsStrategy getStrategy(String courseId) {
        if (isCourseMigrated(courseId)) {
            return new SqlSessionResultsStrategy();
        } else {
            return new DatastoreSessionResultsStrategy();
        }
    }

}
