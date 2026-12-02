<?xml version="1.0" encoding="UTF-8"?>
<tileset version="1.10" name="woodland-understory" tilewidth="176" tileheight="288" tilecount="7" columns="0" objectalignment="bottomleft">
 <grid orientation="orthogonal" width="32" height="32" />
 <tile id="1" type="PhysicObject">
  <properties>
   <property name="atlasKey" value="woodland-ash" />
   <property name="reserveImage" type="bool" value="true" />
   <property name="spacingPx" type="int" value="8" />
  </properties>
  <image source=".art/four-realms-v2/woodland-ash.png" width="160" height="256" />
  <objectgroup>
   <object id="1" name="roots" x="61" y="211" width="38" height="27" />
  </objectgroup>
 </tile>
 <tile id="4" type="PhysicObject">
  <properties>
   <property name="atlasKey" value="woodland-snag" />
   <property name="reserveImage" type="bool" value="true" />
   <property name="spacingPx" type="int" value="8" />
  </properties>
  <image source=".art/four-realms-v2/woodland-snag.png" width="160" height="288" />
  <objectgroup>
   <object id="1" name="roots" x="54" y="241" width="44" height="30" />
  </objectgroup>
 </tile>
 <tile id="6" type="PhysicObject">
  <properties>
   <property name="atlasKey" value="woodland-beech" />
   <property name="reserveImage" type="bool" value="true" />
   <property name="spacingPx" type="int" value="8" />
  </properties>
  <image source=".art/four-realms-v2/woodland-beech.png" width="160" height="224" />
  <objectgroup>
   <object id="1" name="roots" x="63" y="186" width="37" height="22" />
  </objectgroup>
 </tile>
 <tile id="7" type="PhysicObject">
  <properties>
   <property name="atlasKey" value="woodland-stump" />
   <property name="reserveImage" type="bool" value="true" />
   <property name="spacingPx" type="int" value="4" />
  </properties>
  <image source=".art/four-realms-v2/woodland-stump.png" width="176" height="160" />
  <objectgroup>
   <object id="1" name="bole" x="53" y="92" width="65" height="41" />
  </objectgroup>
 </tile>
 <tile id="9">
  <properties>
   <property name="reserveImage" type="bool" value="false" />
   <property name="spacingPx" type="int" value="2" />
  </properties>
  <image source=".art/four-realms-v2/woodland-wood-sorrel.png" width="32" height="32" />
 </tile>
 <tile id="12">
  <properties>
   <property name="reserveImage" type="bool" value="false" />
   <property name="spacingPx" type="int" value="2" />
  </properties>
  <image source=".art/four-realms-v2/woodland-fiddleheads.png" width="32" height="32" />
 </tile>
 <tile id="14">
  <properties>
   <property name="reserveImage" type="bool" value="false" />
   <property name="spacingPx" type="int" value="4" />
  </properties>
  <image source=".art/four-realms-v2/woodland-berry-sprig.png" width="32" height="32" />
 </tile>
</tileset>
