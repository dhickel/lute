<?xml version="1.0" encoding="UTF-8"?>
<tileset version="1.10" name="village-yards" tilewidth="160" tileheight="192" tilecount="3" columns="0" objectalignment="bottomleft">
 <grid orientation="orthogonal" width="32" height="32"/>
 <tile id="3" type="PhysicObject">
  <properties>
   <property name="atlasKey" value="village-cottage"/>
   <property name="reserveImage" type="bool" value="true"/>
   <property name="spacingPx" type="int" value="8"/>
   <property name="streetSide" value="s"/>
   <property name="doorOffsetPx" type="int" value="51"/>
  </properties>
  <image source=".art/village-v1/village-cottage.png" width="160" height="192"/>
  <objectgroup><object id="1" name="foundation" x="13" y="128" width="126" height="42"/></objectgroup>
 </tile>
 <tile id="7">
  <properties>
   <property name="reserveImage" type="bool" value="false"/>
   <property name="spacingPx" type="int" value="4"/>
  </properties>
  <image source=".art/village-v1/village-flowers.png" width="32" height="32"/>
 </tile>
 <tile id="11">
  <properties>
   <property name="reserveImage" type="bool" value="false"/>
   <property name="spacingPx" type="int" value="0"/>
  </properties>
  <image source=".art/village-v1/village-blooms.png" width="32" height="32"/>
 </tile>
</tileset>
