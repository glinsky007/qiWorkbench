/*
 * MockQiComponent.java
 *
 * Created on November 14, 2007, 9:56 AM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package com.bhpb.testutils;

import com.bhpb.qiworkbench.ComponentDescriptor;
import com.bhpb.qiworkbench.IqiMessageHandler;
import com.bhpb.qiworkbench.QiProjectDescriptor;
import com.bhpb.qiworkbench.QiWorkbenchMsg;
import com.bhpb.qiworkbench.api.IQiWorkbenchMsg;
import com.bhpb.qiworkbench.compAPI.MessagingManager;
import com.bhpb.qiworkbench.compAPI.MsgUtils;
import com.bhpb.qiworkbench.compAPI.QIWConstants;
import com.bhpb.qiworkbench.compAPI.QiProjectDescUtils;
import com.bhpb.qiworkbench.messageFramework.DispatcherConnector;
import com.bhpb.qiworkbench.messageFramework.MessageDispatcher;
import com.bhpb.qiworkbench.workbench.QiComponentBase;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.logging.Logger;

/**
 *
 * @author folsw9
 */
public class MockQiComponent  extends QiComponentBase implements IqiMessageHandler, Runnable {
    private static final Logger logger = Logger.getLogger(MockQiComponent.class.toString());
    
    // Messaging Manager for this adaptor
    private MessagingManager messagingMgr;
    // flag to tell run method to exit
    private boolean stopThread = false;
    
    //This delegate exists to add debugging code to a proxy of this class
    private IqiMessageHandler processorDelegate;
    
    /** Component descriptor of associated qiProject Manager. null means no association with a PM has been made. */
    private ComponentDescriptor projMgrDesc = null;
    
    /** Metadata of project associated with */
    private QiProjectDescriptor qiProjDesc = new QiProjectDescriptor();
    
    private HashMap<String, Object> responseMap = new HashMap<String, Object>();
    
    public QiProjectDescriptor getQiProjectDescriptor() {
        return qiProjDesc;
    }
    
    /** Unique, system wide ID (CID) */
    private String myCID = "";
    private static int saveAsCount = 0;
    
    public String getCID() {
        return myCID;
    }
    
    /** Creates a new instance of MockQiComponent */
    public MockQiComponent() {
    }
    
    public MessagingManager getMessagingMgr() {
        return messagingMgr;
    }
    
    public void init() {
        
        logger.info("Starting init...");
        try {
            QIWConstants.SYNC_LOCK.lock();
            
            messagingMgr = new MessagingManager();
            
            myCID = Thread.currentThread().getName();
            
            logger.info("myCID: " + myCID);
            // register self with the Message Dispatcher
            // This Mock is pretending to be a bhpViewer agent
            messagingMgr.registerComponent(QIWConstants.VIEWER_AGENT_COMP, QIWConstants.BHP_VIEWER_NAME, myCID);
            
            // notify the startup method initialization finished
            QIWConstants.SYNC_LOCK.unlock();
            super.setInitSuccessful(true);
        } catch (Exception e) {
            super.setInitSuccessful(false);
            super.addInitException(e);
            logger.severe("Exception caught in Bhp2DviewerAgent.init() : " + e.getMessage());
        } finally {
            super.setInitFinished(true);
        }
        logger.info("Init ended.");
    }
    
    /**
     * Find the request matching the response and process the response based on the request.
     */
    public void processMsg(IQiWorkbenchMsg msg) {
        /** Request that matches the response */
        IQiWorkbenchMsg request = null;
        
        // Check if a response. If so, process and consume response
        if (messagingMgr.isResponseMsg(msg)) {
            logger.info("Mock component '" + getCID() + "' received a response: " + msg.getCommand());
            request = messagingMgr.checkForMatchingRequest(msg);
            if (request == null)
                logger.info("Mock component response did not match a non-null request");
            else {
                logger.info("Mock component matched a non-null request.");
                responseMap.put(msg.getCommand(), msg.getContent());
            }
        } else {
            if (msg.getCommand().compareTo("SEND_TEST_RESPONSE") == 0) {
                logger.info("Request command matched SEND_TEST_REPONSE, sending test response...");
                messagingMgr.sendResponse(msg, QIWConstants.STRING_TYPE, "TEST RESPONSE");
            } else {
                logger.info("No action for msg.getCommand() == " + msg.getCommand());
            }
        }
    }
    
    /** Initialize the 2D viewer, then start processing messages it receives.
     */
    public void run() {
        logger.info("Starting run...");
        
        // initialize the 2D viewer
        init();
        
        // process any messages received from other components
        while (stopThread == false) {
            
            //Check if associated with a PM. If not (because was restored), discover the PM
            //with a matching PID. There will be one once its GUI comes up.
            String myPid = QiProjectDescUtils.getPid(qiProjDesc);
            while (projMgrDesc == null && !myPid.equals("")) {
                //NOTE: Request will stay forwever on outstanding request list if no PM with matching PID.
                //      This can occur when restoring the workbench and the PM hasn't been restored
                //      or it is being restored but its GUI is not yet up.
                //Message Dispatcher will broadcast command to all PMs. Only PM with matching PID
                //will send back a response.
                messagingMgr.sendRequest(QIWConstants.CMD_MSG, QIWConstants.GET_ASSOC_PROJMGR_CMD, QIWConstants.STRING_TYPE, myPid);
                try {
                    //wait and then try again
                    Thread.currentThread().sleep(1000);
                    //if a message arrived, process it. It probably is the response from a PM.
                    if (!messagingMgr.isMsgQueueEmpty()) break;
                } catch (InterruptedException ie) {
                    continue;
                }
            }
            
            IQiWorkbenchMsg msg = messagingMgr.peekNextMsg();
            //if a data message with skip flag set to true, it will not be processed here
            //instead it will be claimed by calling getMatchingResponseWait
            if (msg != null) {
                // If it is a response with a timed-out request, dequeue it
                if (msg.getMsgKind().equals(QIWConstants.DATA_MSG) && msg.skip()) {
                    if (messagingMgr.getMatchingOutstandingRequest(msg) == null) {
                        msg = messagingMgr.getNextMsg();
                        logger.warning("Consuming response message which lacks a matching outstanding request. Response msg: " + msg);
                    }
                } else { // it is a request or asynchronous response, process it
                msg = messagingMgr.getNextMsgWait();
                if (processorDelegate != null) {
                    logger.info("Processor delegate non-null, delegating processing through IqiMessageHandler interface " + processorDelegate);
                    processorDelegate.processMsg(msg);
                }
                else {
                    logger.info("Processor delegate is null, processing my own message");
                    processMsg(msg);
                }
                }
            }
        }
        
        logger.info("Run ended.");
    }
    
    /** Launch the mock component:
     *  <ul>
     *  <li>Start up the viewer's thread which will initialize the viewer.</li>
     *  </ul>
     * <p>
     * NOTE: Each thread's init() must finish before another thread is
     * started. This is accomplished by monitoring the SYNC_LOCK object.
     */
    public void startComponent(String cid) {
        logger.info("Starting new thread with cid: " + cid);
        Thread viewerThread = new Thread(this, cid);
        viewerThread.start();
        long threadId = viewerThread.getId();
        logger.info("MockQiComponent Thread-"+Long.toString(threadId)+" started");
        
        // When the viewer's init() is finished, it will release the lock
        // wait until the viewers's init() has finished
        QIWConstants.SYNC_LOCK.lock();
        QIWConstants.SYNC_LOCK.unlock();
        logger.info("MockQiComponent init finished");
    }
    
    public void setProcessorDelegate(IqiMessageHandler msgHandler) {
        this.processorDelegate = msgHandler;
    }
    
    /**
     * Return the latest response to cmd which was received by this MockQiComponent.
     */
    
    public Object getResponse(String cmd) {
        return responseMap.get(cmd);
    }
    
    public MessagingManager getMessagingManager() {
        return messagingMgr;
    }
    
    public String getLocationPref() {
        return messagingMgr.getLocationPref();
    }
    
    public void setTomcatLoc(String runtimeURL) {
        messagingMgr.setTomcatURL(runtimeURL);
    }
    
    public void setLocationPref(String locPref) {
        messagingMgr.setLocationPref(locPref);
    }
    
    /**
     * If server is remote, get the name of its OS, and the OS's line and file
     * separators. Mainly used by the Project Selector dialog when the user has
     * selected a server and location preference, and then must select a project
     * on that server.
     * @param locPref Location preference of runtime Tomcat server
     * @return List of items: [0] OS name; [1] OS file separator; [2] OS line separator
     */
    public ArrayList<String> getRemoteOSInfo(String locPref) {
        if (locPref.equals(QIWConstants.LOCAL_PREF))
           return null;
        IQiWorkbenchMsg request = new QiWorkbenchMsg(myCID, MessageDispatcher.getInstance().getRuntimeServletDispDesc().getCID(), QIWConstants.CMD_MSG, QIWConstants.GET_REMOTE_OS_INFO_CMD, MsgUtils.genMsgID(), "", "");
        IQiWorkbenchMsg response = DispatcherConnector.getInstance().sendRequestMsg(request);
        return (ArrayList<String>)response.getContent();
    }
}