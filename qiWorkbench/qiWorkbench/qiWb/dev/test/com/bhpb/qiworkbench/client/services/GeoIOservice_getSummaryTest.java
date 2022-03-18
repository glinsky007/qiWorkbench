package com.bhpb.qiworkbench.client.services;

import com.bhpb.geoio.filesystems.FileSystemConstants;
import com.bhpb.geoio.filesystems.metadata.GeoFileDataSummary;
import com.bhpb.geoio.filesystems.metadata.SeismicFileMetadata;
import com.bhpb.qiworkbench.IqiMessageHandler;
import com.bhpb.qiworkbench.api.IComponentDescriptor;
import com.bhpb.qiworkbench.api.IMessagingManager;
import com.bhpb.qiworkbench.api.IQiWorkbenchMsg;
import com.bhpb.qiworkbench.compAPI.QIWConstants;
import com.bhpb.qiworkbench.messageFramework.MessageDispatcher;
import com.bhpb.qiworkbench.messageFramework.MessageDispatcher_getResponseWait_Timeout_And_Response_Test;
import com.bhpb.testutils.MockQiComponent;
import com.bhpb.testutils.QiWorkbenchProxyFactory;
import java.util.ArrayList;
import java.util.logging.Logger;
import junit.framework.TestCase;

public class GeoIOservice_getSummaryTest extends TestCase {
    QiWorkbenchProxyFactory factory;
    MockQiComponent mock1;
    IqiMessageHandler comp1;
    
    private static final Logger logger = Logger.getLogger(MessageDispatcher_getResponseWait_Timeout_And_Response_Test.class.toString());
    private static final String TEST_FILE_NAME = "/scratch/qiProjects/demo/datasets/gathers.dat";
    private static final int TIMEOUT = 30*60*1000; //30 minutes
    
    public void setUp() throws NoSuchMethodException, InterruptedException {
        factory = new QiWorkbenchProxyFactory();
        assertNotNull(factory);
        
        setUpMessageDispatcher();
        mock1 = setUpMockQiComponent();
        
        comp1 = setUpProxy(mock1);
    }
    
    public GeoIOservice_getSummaryTest() {
    }
    
    private void setUpMessageDispatcher() {
        System.setProperty("deployServerURL","http://localhost:8080");   
        System.setProperty("install","false");
        
        MessageDispatcher.mainNoGUI();
        
        MessageDispatcher dispatcher  = MessageDispatcher.getInstance();
        assertTrue(dispatcher.isInitSuccessful());
    }
    
    private MockQiComponent setUpMockQiComponent()  {
        MockQiComponent mock = new MockQiComponent();
        assertNotNull(mock);
        mock.isInitFinished(); // test mock functionality
        
        return mock;
    }
    
    private IqiMessageHandler setUpProxy(IqiMessageHandler component) throws NoSuchMethodException {
        Object proxy = factory.createProxy(component);
        assertNotNull(proxy);
        
        IqiMessageHandler proxyComponent = (IqiMessageHandler) proxy;
        proxyComponent.isInitFinished(); // test proxy invocation of mock functionality
        
        return (IqiMessageHandler) proxyComponent;
    }
    
    public void testGetSummary() throws InterruptedException, NoSuchMethodException {
        mock1.startComponent("MOCK1");
        
        Thread.sleep(2000);

        //TODO this should either get the same lock as MockQiComponent.init() or else getCID() should be synchronized on that lock
        logger.info("Mock1.getCID() = " + comp1.getCID());
        
        IComponentDescriptor cd1 = MessageDispatcher.getInstance().getComponentDesc(comp1.getCID());
        
        assertNotNull("md.getComponentDesc() returned null comp descriptor for CID: " +comp1.getCID(), cd1);
        
        SeismicFileMetadata metadata = getMetadata();
        
        GeoFileDataSummary summary = getSummary(metadata);
        
        assertNotNull(summary);
        
        logger.info("Summary data: ");
        logger.info(summary.toString());
        
        assertTrue("summary data does not have the correct test values for file: " + TEST_FILE_NAME, hasCorrectTestValues(summary));
    }
    
    private SeismicFileMetadata getMetadata() {
        SeismicFileMetadata metadata = null;
        
        logger.info("Getting metadata for " + TEST_FILE_NAME);
        ArrayList<String> params = new ArrayList<String>();
        params.add(QIWConstants.REMOTE_SERVICE_PREF);
        params.add(FileSystemConstants.BHP_SU_FORMAT);
        params.add(TEST_FILE_NAME);
        params.add(FileSystemConstants.FILE_METADATA_DATA);
        
        IMessagingManager msgMgr = mock1.getMessagingManager();
        String geoIORequestID = msgMgr.sendRequest(QIWConstants.CMD_MSG,
                QIWConstants.READ_GEOFILE_CMD, QIWConstants.ARRAYLIST_TYPE, params, true);
        
        if (geoIORequestID == null) {
            String errorMsg = "Unable to send " + QIWConstants.READ_GEOFILE_CMD;
            fail(errorMsg);
        } else {
            // wait for the response, which will come.
            // The time to read the data is indefinite because it depends on the
            // amount of data to be read. Wait up to 1/2 hour. Either all of
            // the data will have been read by then or an abnormal response is
            // returned because of an IO error.
            // TODO: update this with some sort of progress indicator
            IQiWorkbenchMsg response = msgMgr.getMatchingResponseWait(geoIORequestID, TIMEOUT);
            if (response == null) {
                String errorMsg = "Unable to get response of " + QIWConstants.READ_GEOFILE_CMD + " after " + TIMEOUT + " seconds.";
                logger.warning(errorMsg);
                fail(errorMsg);
            } else {
                if (response.isAbnormalStatus()) {
                    String errorMsg = "Unable to get metadata for geoFile " + TEST_FILE_NAME;
                    fail(errorMsg);
                }
                Object contentType = response.getContentType();
                Object content = response.getContent();
                
                if (QIWConstants.ARRAYLIST_TYPE.equals(contentType)) {
                    ArrayList contentList = (ArrayList) content;
                    
                    //validate this is a response with the geoFile's metadata
                    String fileFormat = (String) contentList.get(0);
                    String dataType = (String) contentList.get(1);
                    if (!fileFormat.equals(FileSystemConstants.BHP_SU_FORMAT) ||
                            !dataType.equals(FileSystemConstants.FILE_METADATA_DATA)) {
                        String errorMsg = "Not a response containing geoFile metadata"+response;
                        logger.warning(errorMsg);
                        fail(errorMsg);
                    }
                    
                    metadata = (SeismicFileMetadata)contentList.get(2);
                    
                    assertNotNull("Got NULL metadata from non-null, non-abnormal response: " + response.toString());
                    
                    logger.info("METADATA for " + TEST_FILE_NAME);
                    
                    logger.info(metadata.toString());
                    
                }
            }
        }
        
        return metadata;
    }
    
    private GeoFileDataSummary getSummary(SeismicFileMetadata metadata) {
        GeoFileDataSummary summaryData = null;
        
        IMessagingManager msgMgr = mock1.getMessagingManager();
        
        ArrayList params = new ArrayList<String>();
        params.add(mock1.getMessagingManager().getLocationPref());
        params.add(FileSystemConstants.BHP_SU_FORMAT);
        
        //params.add(dsProps);
        //TODO the DatasetPropeties class in the qiViewer project is now redundant - it should use the following
        //class from geoio instead
        
        com.bhpb.geoio.filesystems.properties.SeismicProperties geoioDatasetProps = new
                com.bhpb.geoio.filesystems.properties.SeismicProperties(metadata);
        params.add(geoioDatasetProps);
        
        params.add(FileSystemConstants.TRACE_SUMMARY_DATA);
        
        String geoIORequestID = msgMgr.sendRequest(QIWConstants.CMD_MSG,
                QIWConstants.READ_GEOFILE_CMD, QIWConstants.ARRAYLIST_TYPE, params, true);
        
        
        if (geoIORequestID == null) {
            String errorMsg = "Unable to send " + QIWConstants.READ_GEOFILE_CMD;
            logger.warning(errorMsg);
            fail(errorMsg);
        } else {
            // wait for the response, which will come.
            // The time to read the data is indefinite because it depends on the
            // amount of data to be read. Wait up to 1/2 hour. Either all of
            // the data will have been read by then or an abnormal response is
            // returned because of an IO error.
            // TODO: update this with some sort of progress indicator
            IQiWorkbenchMsg response = msgMgr.getMatchingResponseWait(geoIORequestID, TIMEOUT);
            if (response == null) {
                String errorMsg = "Unable to get response of " + QIWConstants.READ_GEOFILE_CMD + " after " + TIMEOUT + " seconds.";
                logger.warning(errorMsg);
                fail(errorMsg);
            } else {
                if (response.isAbnormalStatus()) {
                    String errorMsg = "Unable to get TRACE_SUMMARY_DATA for datasetProperties " + geoioDatasetProps.toString();
                    logger.warning(errorMsg);
                    fail(errorMsg);
                }
                Object contentType = response.getContentType();
                Object content = response.getContent();
                
                if (QIWConstants.ARRAYLIST_TYPE.equals(contentType)) {
                    ArrayList contentList = (ArrayList) content;
                    
                    //validate this is a response with the geoFile's metadata
                    String fileFormat = (String) contentList.get(0);
                    String dataType = (String) contentList.get(1);
                    if (!fileFormat.equals(FileSystemConstants.BHP_SU_FORMAT) ||
                            !dataType.equals(FileSystemConstants.TRACE_SUMMARY_DATA)) {
                        String errorMsg = "Not a response containing geoFile TRACE_SUMMARY_DATA" + response;
                        logger.warning(errorMsg);
                        fail(errorMsg);
                    }
                    
                    summaryData = (GeoFileDataSummary )contentList.get(2);
                    logger.fine("TRACE_SUMMARY_DATA for datasetProperties" + geoioDatasetProps);
                    logger.fine(summaryData.toString());
                    
                    geoioDatasetProps.setSummary(summaryData);
                    
                    logger.fine("Summary data set for dataSetProperties.");
                }
            }
        }
        return summaryData;
    }
    
    private boolean hasCorrectTestValues(GeoFileDataSummary summary) {
         if (summary.isFixedSamplesPerTrace() != true) {
            logger.info("summary.isFixedSamplesPerTrace() did not equals expected value: true, it was: " 
                    + summary.isFixedSamplesPerTrace());
            return false;
        }
        
        if ("IBM_FLOAT4_FORMAT".compareTo(summary.getSampleFormat().toString()) != 0) {
            logger.info("summary.getSampleFormat() did not equals expected value : IBM_FLOAT4_FORMAT, it was: " 
                    + summary.getSampleFormat());
            return false;
        }
        
        if (-0.97598 != summary.getMinAmplitude()) {
            logger.info("summary.getMinAmplitude() did not equal expected value: -0.97598, it was:" 
                    + summary.getMinAmplitude());
            return false;
        }
        
        if (0.974089 != summary.getMaxAmplitude()) {
            logger.info("summary.getMaxAmplitude() did not equal expectd value : 0.974089, it was: " 
                    + summary.getMaxAmplitude());
            return false;
        }
        
        if (!("-2.74E-4".equals(new Double(summary.getAverage()).toString()))) {
            logger.info("summary.getAverage() did not equal expected value: -2.74E-4, it was: " 
                    + summary.getAverage());
            return false;
        }
        
        if (!("0.045241".equals(new Double(summary.getRMS()).toString()))) {
            logger.info("summary.getRMS() did not equal expected value: 0.045241, it was: " 
                    + summary.getRMS());
            return false;
        }
        
        
        if (8080 != summary.getNumberOfTraces()) {
            logger.info("summary.getNumberOfTraces() did not equal expected value: 8080, it was: " 
                    + summary.getNumberOfTraces());     
            return false;
        }
        
        if (4.0 != summary.getSampleRate()) {
            logger.info("summary.getSampleRate() did not equal the expected value: 4.0, it was: " 
                    + summary.getSampleRate());       
            return false;
        }
        
        if (2001 != summary.getSamplesPerTrace()) {
            logger.info("summary.getSamplesPerTrace() did not equal the expected value: 2001, it was: " 
                    + summary.getSamplesPerTrace());
        
            return false;
        }
        
        if (0.0 != summary.getSampleStart()) {
            logger.info("summary.getSampleStart() did not equal the expected value: 0.0, it was: " 
                    + summary.getSampleStart());
            return false;
        }
        
        /* remove this method? getStartValue() seems to replicate getSampleStart */
        /*
        if (0.0 != summary.getStartValue()) {
            logger.info("summary.getStartValue() did not equal the expected value:  0.0, it was:" 
                    + summary.getStartValue());
        
           return false; 
        }
        */
         
        if (!("TIME_UNIT".equals(summary.getSampleUnits().toString()))) {
            logger.info("summary.getSampleUnits() did not equal the expecte value: TIME_UNIT, it was" + summary.getSampleUnits());
            return false;
        }
        
        return true;
    }
}