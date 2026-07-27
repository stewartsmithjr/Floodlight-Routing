/*******************

Team members and IDs:
Name1 ID1
Name2 ID2
Name3 ID3

*******************/

package net.floodlightcontroller.myrouting;

import java.util.Collection;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

import org.openflow.protocol.OFFlowMod;
import org.openflow.protocol.OFMatch;
import org.openflow.protocol.OFMessage;
import org.openflow.protocol.OFPacketIn;
import org.openflow.protocol.OFType;
import org.openflow.protocol.action.OFAction;
import org.openflow.protocol.action.OFActionOutput;

import net.floodlightcontroller.core.FloodlightContext;
import net.floodlightcontroller.core.IOFMessageListener;
import net.floodlightcontroller.core.IOFSwitch;
import net.floodlightcontroller.core.module.FloodlightModuleContext;
import net.floodlightcontroller.core.module.FloodlightModuleException;
import net.floodlightcontroller.core.module.IFloodlightModule;
import net.floodlightcontroller.core.module.IFloodlightService;
import net.floodlightcontroller.core.IFloodlightProviderService;
import net.floodlightcontroller.devicemanager.IDevice;
import net.floodlightcontroller.devicemanager.IDeviceService;
import net.floodlightcontroller.devicemanager.SwitchPort;

import java.util.ArrayList;
import java.util.Set;

import net.floodlightcontroller.linkdiscovery.ILinkDiscoveryService;
import net.floodlightcontroller.linkdiscovery.LinkInfo;
import net.floodlightcontroller.packet.Ethernet;
import net.floodlightcontroller.packet.IPv4;
import net.floodlightcontroller.routing.Link;
import net.floodlightcontroller.routing.Route;
import net.floodlightcontroller.routing.RouteId;
import net.floodlightcontroller.staticflowentry.IStaticFlowEntryPusherService;
import net.floodlightcontroller.topology.NodePortTuple;

import org.openflow.util.HexString;
import org.openflow.util.U8;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MyRouting implements IOFMessageListener, IFloodlightModule {

	protected IFloodlightProviderService floodlightProvider;
	protected Set<Long> macAddresses;
	protected static Logger logger;
	protected IDeviceService deviceProvider;
	protected ILinkDiscoveryService linkProvider;

	protected Map<Long, IOFSwitch> switches;
	protected Map<Link, LinkInfo> links;
	protected Collection<? extends IDevice> devices;

	protected static int uniqueFlow;
	protected IStaticFlowEntryPusherService flowPusher;
	protected boolean printedTopo = false;

	@Override
	public String getName() {
		return MyRouting.class.getSimpleName();
	}

	@Override
	public boolean isCallbackOrderingPrereq(OFType type, String name) {
		return (type.equals(OFType.PACKET_IN)
				&& (name.equals("devicemanager") || name.equals("topology")) || name
					.equals("forwarding"));
	}

	@Override
	public boolean isCallbackOrderingPostreq(OFType type, String name) {
		return false;
	}

	@Override
	public Collection<Class<? extends IFloodlightService>> getModuleServices() {
		return null;
	}

	@Override
	public Map<Class<? extends IFloodlightService>, IFloodlightService> getServiceImpls() {
		return null;
	}

	@Override
	public Collection<Class<? extends IFloodlightService>> getModuleDependencies() {
		Collection<Class<? extends IFloodlightService>> l = new ArrayList<Class<? extends IFloodlightService>>();
		l.add(IFloodlightProviderService.class);
		l.add(IDeviceService.class);
		l.add(ILinkDiscoveryService.class);
		return l;
	}

	@Override
	public void init(FloodlightModuleContext context)
			throws FloodlightModuleException {
		floodlightProvider = context.getServiceImpl(IFloodlightProviderService.class);
		deviceProvider = context.getServiceImpl(IDeviceService.class);
		linkProvider = context.getServiceImpl(ILinkDiscoveryService.class);
		flowPusher = context.getServiceImpl(IStaticFlowEntryPusherService.class);
	}

	@Override
	public void startUp(FloodlightModuleContext context) {
		floodlightProvider.addOFMessageListener(OFType.PACKET_IN, this);
	}

	Node switch1 = new Node(1L);
	Node switch2 = new Node(2L);
	Node switch3 = new Node(3L);
	Node switch4 = new Node(4L);
	Node[] switches1 = {switch1,switch2,switch3,switch4};
	@Override
	public net.floodlightcontroller.core.IListener.Command receive(
			IOFSwitch sw, OFMessage msg, FloodlightContext cntx) {
		// Get all switches in the network.
		switches = floodlightProvider.getAllSwitchMap();
		// Get all links in the network.
		links = linkProvider.getLinks();

			
			
		// Print the topology if not yet.

			
			 for (Link link : links.keySet()) {

			        String linkString = link.toString();

			        int srcInt = (int) link.getSrc();
			        int dstInt = (int) link.getDst();
			        int outPrtInt = link.getSrcPort() & 0xffff;
			        int inPrtInt = link.getDstPort() & 0xffff;
			        
			        Node sourceNode = null;
			        Node neighborNode = null;

			        for (Node node : switches1) {
			            if (node.switchId == srcInt) {
			                sourceNode = node;
			            }

			            if (node.switchId == dstInt) {
			                neighborNode = node;
			            }
			        }

			        if (sourceNode != null && neighborNode != null) {
			            sourceNode.addNode(dstInt);
			            sourceNode.addNeighborNode(neighborNode);
			            sourceNode.addLinkPorts(
			            	    dstInt,
			            	    outPrtInt,
			            	    inPrtInt
			            	);
			        }
			    }
		if (!printedTopo) {
			System.out.println("*** Print topology");

		
			
			printNeigbors(switch1);
			printNeigbors(switch2);
			printNeigbors(switch3);
			printNeigbors(switch4);
			printedTopo = true;
		}


		// eth is the packet sent by a switch and received by floodlight.
		Ethernet eth = IFloodlightProviderService.bcStore.get(cntx,
				IFloodlightProviderService.CONTEXT_PI_PAYLOAD);

		// We process only IP packets of type 0x0800.
		if (eth.getEtherType() != 0x0800) {
			return Command.CONTINUE;
		}
		else{
			System.out.println("*** New flow packet");

			// Parse the incoming packet.
			OFPacketIn pi = (OFPacketIn)msg;
			// The variable match contains source and destination IPs.
			OFMatch match = new OFMatch();
		    match.loadFromPacket(pi.getPacketData(), pi.getInPort());	
			
		   
		    
		   String packetString =  match.loadFromPacket(pi.getPacketData(), pi.getInPort()).toString();
		   
		   
			// Print source and destination IPs.
			// ...
			System.out.println("srcIP: " + getSourceAddress(packetString));
	        System.out.println("dstIP: " + getDestinationAddress(packetString));


			// Calculate the path using Dijkstra's algorithm.
			
			
			DijikStras_Algorithm diji = new DijikStras_Algorithm(switches1);
			
		
			
			String src = getSourceAddress(packetString);
			String dst = getDestinationAddress(packetString);

			String switchSrcId = src.substring(src.lastIndexOf('.') + 1);
			String switchDstId = dst.substring(dst.lastIndexOf('.') + 1);
			
			Integer srcSwitchNum = Integer.parseInt(switchSrcId);
			Integer dstSwitchNum = Integer.parseInt(switchDstId);
			
			Node srcNode = null;
			Node dstNode = null;
			for(Node nodes: switches1) {
				if(nodes.switchId == srcSwitchNum) {
					srcNode = nodes;
				}
				
				else if(nodes.switchId == dstSwitchNum) {
					dstNode = nodes;
				}
			}

			ArrayList<Node> bestPath = diji.LinkStateAlgorithm(srcNode, dstNode);

			List<NodePortTuple> nodeList = new ArrayList<>();

			for (int i = 0; i < bestPath.size() - 1; i++) {

				Node currentNode = bestPath.get(i);
				Node nextNode = bestPath.get(i + 1);

				Integer outPort = currentNode.getOutPortTo(nextNode.switchId);

				Integer nextInPort = currentNode.getInPortFrom(nextNode.switchId);

				if (outPort == null || nextInPort == null) {
					System.out.println("Missing link ports for " + currentNode.switchId + " -> " + nextNode.switchId);

					return Command.CONTINUE;
				}

				nodeList.add(new NodePortTuple(currentNode.switchId.longValue(), outPort));

				nodeList.add(new NodePortTuple(nextNode.switchId.longValue(), nextInPort));
			}
			RouteId routeId = new RouteId(srcNode.switchId.longValue(), dstNode.switchId.longValue());

			Route route = new Route(routeId, nodeList);

			// ...
			System.out.println(route.getPath());

			// Write the path into the flow tables of the switches on the path.
			if (route != null) {
				installRoute(route.getPath(), match);
			}
			
			return Command.STOP;
		}
	}
	

	// Get switch id of switch that the host IP address is attached to
	private long findSwitchByIP(Integer ipv4Address) {
		// Find matching switches based on IP
		Iterator<? extends IDevice> deviceIterator = deviceProvider.queryDevices(null, null, ipv4Address, null, null);
		
		// Select first matching device
		if (deviceIterator.hasNext()) {
			IDevice device = deviceIterator.next();
			
			// Get device attachment points
			SwitchPort[] attachedSwitches = device.getAttachmentPoints();

			// Select first matching attachment point
			if (attachedSwitches.length >= 1) {
				return attachedSwitches[0].getSwitchDPID();
			}
		}
		return -1;
	}

	// Get port number of switch port that the host IP address is attached to
	private short findPortByIP(Integer ipv4Address) {
		// Find matching switches based on IP
		Iterator<? extends IDevice> deviceIterator = deviceProvider.queryDevices(null, null, ipv4Address, null, null);

		// Select first matching device
		if (deviceIterator.hasNext()) {
			IDevice device = deviceIterator.next();

			// Get device attachment points
			SwitchPort[] deviceSwitchPorts = device.getAttachmentPoints();

			// Select first matching attachment point
			if (deviceSwitchPorts.length >= 1) {
				return (short) deviceSwitchPorts[0].getPort();
			}
		}
		return -1;
	}

	// Install routing rules on switches. The path is a list of NodePortTuples,
	// and each switch on the path has two corresponding tuples (switch, inport)
	// and (switch, outport).
	private void installRoute(List<NodePortTuple> path, OFMatch match) {

		OFMatch m = new OFMatch();

		m.setDataLayerType(Ethernet.TYPE_IPv4)
				.setNetworkSource(match.getNetworkSource())
				.setNetworkDestination(match.getNetworkDestination());

		for (int i = 0; i <= path.size() - 1; i += 2) {
			short inport = path.get(i).getPortId();
			m.setInputPort(inport);
			List<OFAction> actions = new ArrayList<OFAction>();
			OFActionOutput outport = new OFActionOutput(path.get(i + 1)
					.getPortId());
			actions.add(outport);

			OFFlowMod mod = (OFFlowMod) floodlightProvider
					.getOFMessageFactory().getMessage(OFType.FLOW_MOD);
			mod.setCommand(OFFlowMod.OFPFC_ADD)
					.setIdleTimeout((short) 0)
					.setHardTimeout((short) 0)
					.setMatch(m)
					.setPriority((short) 105)
					.setActions(actions)
					.setLength(
							(short) (OFFlowMod.MINIMUM_LENGTH + OFActionOutput.MINIMUM_LENGTH));
			flowPusher.addFlow("routeFlow" + uniqueFlow, mod,
					HexString.toHexString(path.get(i).getNodeId()));
			uniqueFlow++;
		}
	}
	
	private int getSourceNode(String s) {
		
		
		int start = s.indexOf("src=");
		int end = s.indexOf(" outPort");

		String src = s.substring(start, end);
		
		
		String last = src.substring(src.lastIndexOf(':')+1);
		int nodeInt = Integer.parseInt(last);
		
		
		
		return nodeInt;
	}
	
	private int getDestinationNode(String s) {
		
		int start = s.indexOf("dst=");
		int end = s.lastIndexOf(",");

		String dst= s.substring(start, end);
		
		
		String last = dst.substring(dst.lastIndexOf(':')+1);
		int nodeInt = Integer.parseInt(last);
		
		
		return nodeInt;
	}

	private int getOutPort(String s) {

		int start = s.indexOf("outPort="+ "outPort=".length());
		int end = s.indexOf(",");

		String src = s.substring(start, end);

		int nodeInt = Integer.parseInt(src);

		return nodeInt;
	}

	private int getInPort(String s) {

		int start = s.indexOf("inPort="+"inPort=".length());
		int end = s.indexOf(",");

		String src = s.substring(start, end);

		
		int nodeInt = Integer.parseInt(src);

		return nodeInt;
	}

	
	private void printNeigbors(Node node) {
		
		int switchId = node.switchId;
		
		System.out.print("Switch: "+switchId);
		
		System.out.print(" Neigbors: ");
		for(Integer neigbor: node.neigbors) {
			
			System.out.print(neigbor+", ");
		}
		System.out.println();
	}
	
	private String getSourceAddress(String s) {
		int start = s.indexOf("nw_src=");
		int end = s.lastIndexOf("/32");

		String src = s.substring(start, end);
		
		return src;
		
		
		
	}
	private String getDestinationAddress(String s) {
		int start = s.indexOf("nw_dst=");
		int end = s.indexOf("/32");

		String dst= s.substring(start, end);
		
		return dst;
	}
	
	
}
class Node{
	//create a node that stores neigbors into a arrayList
	ArrayList<Integer> neigbors = new ArrayList<>();
	
	ArrayList<Node> neighBorNodes = new ArrayList<>();
	
	Map<Node,Double> costToNode = new HashMap<>();
	
	
	Map<Integer, Integer> outPortToNeighbor = new HashMap<>();
	Map<Integer, Integer> inPortFromNeighbor = new HashMap<>();
	Node previous = null;
	Boolean leastCostFound = false;
	
	Integer switchId;
	public Node(Long switchid) {
		
		this.switchId = switchid.intValue();
	}
	
	public void addNode(Integer node)
	{
		if(!neigbors.contains(node)) {
			neigbors.add(node);
		}
		
	}
	public void addNeighborNode(Node n) {
		if(!neighBorNodes.contains(n)) {
			
			neighBorNodes.add(n);
		}
	}

	public ArrayList<Integer> getNeighborsList() {
		return neigbors;
		
	}
	public void setPreviousNode(Node p) {
		previous = p;
	}
	
	@Override
	public String toString() {
	    return "Switch " + switchId;
	}
	
	public void addLinkPorts(
	        Integer neighborId,
	        Integer outPort,
	        Integer inPort) {

	    outPortToNeighbor.put(neighborId, outPort);
	    inPortFromNeighbor.put(neighborId, inPort);
	}

	public Integer getOutPortTo(Integer neighborId) {
	    return outPortToNeighbor.get(neighborId);
	}

	public Integer getInPortFrom(Integer neighborId) {
	    return inPortFromNeighbor.get(neighborId);
	}
}
class DijikStras_Algorithm{ 

    Node[] nodesMap = new Node[4]; //map of Switches(nodes)

   

    public DijikStras_Algorithm(Node[] n ){ //initialization

        nodesMap = n; 

    } 
    
    int pathCost(Node src, Node dst) {
    	
    	int cost = 0;
    	int srcId = src.switchId;
    	int dstId = dst.switchId;
    			
    	Boolean evnSrc = srcId%2 == 0;
    	Boolean evnDst = dstId%2==0;
    	if((evnSrc) &&( evnDst)) {
    		cost = 100;
    	}
    	else if(!(evnSrc )&&!(evnDst)) {
    		cost = 1;
    	}
    	else {
    		cost = 10;
    	}
    	
    	return cost;
    }

    ArrayList<Node> LinkStateAlgorithm(Node u, Node dst){ 

    	
    	ArrayList<Node> bestRoute = new ArrayList<>();
    	
       
        double leastCostPath = 0.0;  // c(u,v)

      //u is the source node 

      
        for(int i = 0; i< nodesMap.length; i++){ 

        	int v = nodesMap[i].switchId;
        	
        	u.costToNode.put(u, 0.0);
        	u.leastCostFound = true;
        	Node currentNode =nodesMap[i];
        	
        	Boolean isNeigbor = u.neigbors.contains(v);
          if(isNeigbor) {
        	  int cost = pathCost(u,currentNode);
        	  
        	  currentNode.setPreviousNode(u);
        	  leastCostPath = (double)cost;
        	  
        	  u.costToNode.put(currentNode, leastCostPath); //leastcost to the neighbors
          }
          else {
        	  leastCostPath = Double.POSITIVE_INFINITY;
        	  u.costToNode.put(currentNode,leastCostPath);
          }
         
        } 
		while (true) {

			Node leastNode = null;
			Double nCost = Double.POSITIVE_INFINITY; //if this is changed then the node is reachable even as a neighbor to neigboring nodes
			
			for (int i = 0; i<nodesMap.length;i++) { //checks all nodes in map

				
				if (nodesMap[i].leastCostFound) { //if one has its leastcost then skip
					
					//System.out.println(nodesMap[i].leastCostFound);
					continue;
				}

				Double newCost = u.costToNode.get(nodesMap[i]); //get cost of current node in iteratin

				if (newCost < nCost) { //compare against the cost of the others 
					nCost = newCost; //store the smallest cost
					leastNode = nodesMap[i]; //store smallest node
					leastNode.leastCostFound = true; //set smallest to say its least cost is found
					//System.out.println("Switch: "+leastNode.switchId + "Cost: " + newCost);

				}
				
				nCost =  Double.POSITIVE_INFINITY;
				
			}
			if(leastNode == null) {
				break;
			}

			
			if (leastNode.switchId == dst.switchId) {
			    break;
			}
			for (Node unfinalizedNodes : leastNode.neighBorNodes) { //explore the neigbors of the unchecked node with the least cost 

				if (unfinalizedNodes.leastCostFound) {
					continue;
				}

				
				int cost = pathCost(leastNode, unfinalizedNodes); // cost from leastnode to its neighbor

				double leastNodeCost =  u.costToNode.get(leastNode);
				double totalCost = (double) (cost + leastNodeCost); // possible cost from u to the neighbor

				double currentKnownCost = u.costToNode.get(unfinalizedNodes);
				if (totalCost < currentKnownCost) {
					u.costToNode.put(unfinalizedNodes, totalCost);
					unfinalizedNodes.setPreviousNode(leastNode);
					
					
				}
				

			}
			
			
			
			
		}
		
		//System.out.println("Done with loop");
		
		ArrayList<Node>path = new ArrayList<>();
		bestRoute.addAll(getPrevious(dst,u,path));
		
		
		

        return bestRoute; 

    } 
    
    ArrayList<Node>getPrevious(Node current, Node src, ArrayList<Node> path){
    	
    	
    	path.add(current);
    	//System.out.println(current.switchId);
    	if(current!=src) {
    		Node previous = current.previous;
    		
    		
    		getPrevious(previous, src, path);
    		
    	}
    	
    	
    	return path;
    	
    }

}
