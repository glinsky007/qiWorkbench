/*
 * Test the correct number of model traces are read for a given set of keys
 * and their full range and the selected model property. Test the model trace
 * values are correct.
 */
package com.bhpb.qiworkbench.client.services;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.IOException;

import com.bhpb.geoio.filesystems.FileSystemConstants;
import com.bhpb.geoio.filesystems.geofileio.GeoReadData;
import com.bhpb.geoio.filesystems.metadata.GeoFileDataSummary;
import com.bhpb.geoio.filesystems.metadata.ModelFileMetadata;
import com.bhpb.geoio.filesystems.properties.ModelProperties;

import com.bhpb.qiworkbench.IqiMessageHandler;
import com.bhpb.qiworkbench.api.IComponentDescriptor;
import com.bhpb.qiworkbench.api.IDataObject;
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

public class GeoIOservice_getModelTraces2Test extends TestCase {

    QiWorkbenchProxyFactory factory;
    MockQiComponent mock1;
    IqiMessageHandler comp1;
    private static final Logger logger = Logger.getLogger(MessageDispatcher_getResponseWait_Timeout_And_Response_Test.class.toString());
    private static final String TEST_FILE_NAME = "/scratch/qiProjects/demo/datasets/model2.dat";
    //model2 has 22 layers, 3 properties
    private static final String PERMABILITY_PROPERTY = "permeability";
    private static final int TIMEOUT = 30 * 60 * 1000; //30 minutes

    /** Expected trace values */
    static public final String TRACE101_1PROPS = "Model2_T101_1P.txt";
    static final String baseDir = System.getProperty("basedir");
    static final String baseTestFilePath = baseDir + File.separator + "test" + File.separator + "data" + File.separator;

    @Override
    public void setUp() throws NoSuchMethodException, InterruptedException {
        factory = new QiWorkbenchProxyFactory();
        assertNotNull(factory);

        setUpMessageDispatcher();
        mock1 = setUpMockQiComponent();

        comp1 = setUpProxy(mock1);
    }

    public GeoIOservice_getModelTraces2Test() {
    }

    private void setUpMessageDispatcher() {
        System.setProperty("deployServerURL", "http://localhost:8080");
        System.setProperty("install", "false");

        MessageDispatcher.mainNoGUI();

        MessageDispatcher dispatcher = MessageDispatcher.getInstance();
        assertTrue(dispatcher.isInitSuccessful());
    }

    private MockQiComponent setUpMockQiComponent() {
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

    /** Test getting the traces for 1 property */
    public void testGetTraces1() throws InterruptedException, NoSuchMethodException {
        mock1.startComponent("MOCK1");

        Thread.sleep(2000);
        mock1.setTomcatLoc("http://localhost:8080");
        mock1.setLocationPref(QIWConstants.REMOTE_PREF);

        ArrayList<String> remoteOSInfoList = mock1.getRemoteOSInfo(QIWConstants.REMOTE_PREF);
        MessageDispatcher.getInstance().setRemoteOSInfoList(remoteOSInfoList);

        //TODO this should either get the same lock as MockQiComponent.init() or else getCID() should be synchronized on that lock
        logger.info("Mock1.getCID() = " + comp1.getCID());

        IComponentDescriptor cd1 = MessageDispatcher.getInstance().getComponentDesc(comp1.getCID());

        assertNotNull("md.getComponentDesc() returned null comp descriptor for CID: " + comp1.getCID(), cd1);

        ModelFileMetadata metadata = getMetadata();
        ModelProperties geoioDatasetProps = new ModelProperties(metadata);

        GeoFileDataSummary summary = getSummary(geoioDatasetProps);

        assertNotNull(summary);

        geoioDatasetProps.setSummary(summary);

        logger.info("Summary data: ");
        logger.info(summary.toString());

        ArrayList<String> modelProps = new ArrayList<String>();
        modelProps.add(PERMABILITY_PROPERTY);
        GeoReadData geoReadData = getModelTraces(geoioDatasetProps, modelProps);

        //assertTrue("summary data does not have the correct test values for file: " + TEST_FILE_NAME, hasCorrectTestValues(summary));
        //assetNotNull(traces);
        assertNotNull(geoReadData);

        logger.info("Waiting 5 seconds to read all trace data");

        Thread.sleep(5000);

        //assertTrue(geoReadData.isAllDataRead());
        if (geoReadData.isAllDataRead() == false) {
            logger.warning("All data was not read after 5 seconds.");
            logger.info("status was abnormal: " + geoReadData.isAbnormalStatus());
        }

        int numTraces = 0;

        IDataObject trace101 = null;
        while (geoReadData.hasMoreRecords()) {
            IDataObject trace = geoReadData.nextRecord();
            assertNotNull(trace);
            if (numTraces == 101) {
                trace101 = trace;
                break;
            }
            numTraces++;
        }

        assertNotNull("Trace 101 not read", trace101);

        /** Expected line */
        String eline = "";
        /** Actual line */
        String aline = "";

        float[] samples = trace101.getFloatVector();
        BufferedReader ebr = null;
        try {
            //Get expected results
            InputStream in = new FileInputStream(new File(baseTestFilePath + TRACE101_1PROPS));
            InputStreamReader isr = new InputStreamReader(in);
            ebr = new BufferedReader(isr);
            eline = ebr.readLine();

            int cnt = 0;
            int numSamples = samples.length;

            // compare actual and expected results line by line
            while (eline != null && cnt < numSamples) {
                aline = Float.toString(samples[cnt]);
                assertEquals(TRACE101_1PROPS + ": samples are incorrect", eline, aline);
                eline = ebr.readLine();
                cnt++;
            }
            if (cnt != numSamples) {
                fail("More actual samples than expected: actual=" + aline);
            }
            if (eline != null) {
                fail("More expected samples than actual: expected=" + eline);
            }
        } catch (FileNotFoundException fnfe) {
            fail("Could not find expected trace samples file: " + TRACE101_1PROPS + "; error message: " + fnfe.getMessage());
        } catch (IOException ioe) {
            fail("IO error reading expected trace samples: " + TRACE101_1PROPS + "; error message: " + ioe.getMessage());
        } finally {
            if (ebr != null) {
                try {
                    ebr.close();
                } catch (IOException ioe) {
                    logger.warning("While closing BufferedReader, caught: " + ioe.getMessage());
                }
            }
        }
    }

    private ModelFileMetadata getMetadata() {
        ModelFileMetadata metadata = null;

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
                        String errorMsg = "Not a response containing geoFile metadata" + response;
                        logger.warning(errorMsg);
                        fail(errorMsg);
                    }

                    metadata = (ModelFileMetadata) contentList.get(2);

                    assertNotNull("Got NULL metadata from non-null, non-abnormal response: " + response.toString());

                    logger.info("METADATA for " + TEST_FILE_NAME);

                    logger.info(metadata.toString());

                }
            }
        }

        return metadata;
    }

    private GeoFileDataSummary getSummary(ModelProperties geoioDatasetProps) {
        GeoFileDataSummary summaryData = null;
        ModelFileMetadata metadata = (ModelFileMetadata) geoioDatasetProps.getMetadata();

        IMessagingManager msgMgr = mock1.getMessagingManager();

        ArrayList params = new ArrayList<String>();
        params.add(mock1.getMessagingManager().getLocationPref());
        params.add(FileSystemConstants.BHP_SU_FORMAT);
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

                    summaryData = (GeoFileDataSummary) contentList.get(2);
                    logger.fine("TRACE_SUMMARY_DATA for datasetProperties" + geoioDatasetProps);
                    logger.fine(summaryData.toString());

                    geoioDatasetProps.setSummary(summaryData);

                    logger.fine("Summary data set for dataSetProperties.");
                }
            }
        }
        return summaryData;
    }

    public GeoReadData getModelTraces(ModelProperties dsProps, ArrayList<String> modelProps) {
        IMessagingManager msgMgr = mock1.getMessagingManager();

        ArrayList params = new ArrayList<String>();
        params.add(mock1.getLocationPref());
        params.add(FileSystemConstants.BHP_SU_FORMAT);
        params.add(dsProps);
        params.add(FileSystemConstants.MODEL_DATA);
        params.add("0");
        params.add(new Integer(dsProps.getSummary().getNumberOfTraces()).toString());
        params.add(modelProps);

        String geoIORequestID = msgMgr.sendRequest(QIWConstants.CMD_MSG,
                QIWConstants.READ_GEOFILE_CMD, QIWConstants.ARRAYLIST_TYPE, params, true);


        GeoReadData result = null;

        if (geoIORequestID == null) {
            String errorMsg = "Unable to send " + QIWConstants.READ_GEOFILE_CMD;
            logger.warning(errorMsg);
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
            } else {
                if (response.isAbnormalStatus()) {
                    String errorMsg = "Unable to get TRACE_DATA for datasetProperties " + dsProps.toString();
                    logger.warning(errorMsg);
                }
                Object contentType = response.getContentType();
                Object content = response.getContent();

                if (QIWConstants.ARRAYLIST_TYPE.equals(contentType)) {
                    ArrayList contentList = (ArrayList) content;

                    //validate this is a response with the geoFile's metadata
                    String fileFormat = (String) contentList.get(0);
                    String dataType = (String) contentList.get(1);
                    if (!fileFormat.equals(FileSystemConstants.BHP_SU_FORMAT) ||
                            !dataType.equals(FileSystemConstants.MODEL_DATA)) {
                        String errorMsg = "Not a response containing model trace data" + response;
                        logger.warning(errorMsg);
                    }

                    //GeoFileDataSummary summaryData = (GeoFileDataSummary )contentList.get(2);
                    logger.fine("GeoReadData for datasetProperties" + dsProps);
                    result = (GeoReadData) contentList.get(2);

                    logger.fine("Trace data for datasetProperties successfully read.");
                }
            }
        }
        return result;
    }
}
