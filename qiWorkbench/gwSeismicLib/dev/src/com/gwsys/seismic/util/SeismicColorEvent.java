//
// gwSeismicLib - a devkit for a 2D seismic viewer
// This program module Copyright (C) 2006 G&W Systems Consulting Corp. 
// and distributed by BHP Billiton Petroleum under license. 
//
// This program is free software; you can redistribute it and/or modify it 
// under the terms of the GNU General Public License Version 2 as as published 
// by the Free Software Foundation.
// 
// This program is distributed in the hope that it will be useful, 
// but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
// or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License for 
// more details.
// 
// You should have received a copy of the GNU General Public License along with 
// this program; if not, write to the Free Software Foundation, Inc., 
// 51 Franklin Street, Fifth Floor, Boston, MA 02110-1301, USA.
// or visit the link http://www.gnu.org/licenses/gpl.txt.
//
// To contact BHP Billiton about this software you can e-mail info@qiworkbench.org
// or visit http://qiworkbench.org to learn more.
//
package com.gwsys.seismic.util;

import java.util.EventObject;

/**
 * Defines the Event for Color Map.
 * 
 */
public class SeismicColorEvent extends EventObject {

	/**
	 * 
	 */
	private static final long serialVersionUID = -7544431898659146480L;

	/** Type of any changes in ColorMap*/
	public static final int COLORMAP_CHANGED = 0;
	
	private int eventId;

	/**
	 * Constructs new event object.
	 *
	 * @param source source of event 
	 * @param id ID of event
	 */
	public SeismicColorEvent(Object source, int id) {
		super(source);
		eventId = id;
	}
	
	/**
	 * Returns the type of event.
	 *
	 * @return type of event.
	 */
	public int getEventType(){
		return eventId;
	}

}