<?xml version="1.0" encoding="UTF-8"?>
<tileset version="1.10" name="grotto-outcrops" tilewidth="120" tileheight="148" tilecount="5" columns="0" objectalignment="bottomleft">
 <grid orientation="orthogonal" width="32" height="32" />
 <tile id="2" type="PhysicObject">
  <properties>
   <property name="atlasKey" value="grotto-spire" />
   <property name="reserveImage" type="bool" value="true" />
   <property name="spacingPx" type="int" value="4" />
  </properties>
  <image source=".art/four-realms-v2/grotto-spire.png" width="64" height="64" />
  <objectgroup>
   <object id="1" name="foot" x="18" y="40" width="27" height="13" />
  </objectgroup>
 </tile>
 <tile id="5" type="PhysicObject">
  <properties>
   <property name="atlasKey" value="grotto-reed-organ" />
   <property name="reserveImage" type="bool" value="true" />
   <property name="spacingPx" type="int" value="6" />
  </properties>
  <image source=".art/four-realms-v2/grotto-reed-organ.png" width="120" height="148" />
  <objectgroup>
   <object id="1" name="base" x="17" y="98" width="63" height="36" />
   <object id="2" name="spur" x="76" y="77" width="16" height="27" />
  </objectgroup>
 </tile>
 <tile id="8">
  <properties>
   <property name="reserveImage" type="bool" value="false" />
   <property name="spacingPx" type="int" value="4" />
  </properties>
  <image source=".art/four-realms-v2/grotto-cap-pair.png" width="32" height="32" />
 </tile>
 <tile id="11">
  <properties>
   <property name="reserveImage" type="bool" value="false" />
   <property name="spacingPx" type="int" value="4" />
  </properties>
  <image source=".art/four-realms-v2/grotto-sulphur-cap.png" width="32" height="32" />
 </tile>
 <tile id="14">
  <properties>
   <property name="reserveImage" type="bool" value="false" />
   <property name="spacingPx" type="int" value="2" />
  </properties>
  <image source=".art/four-realms-v2/grotto-pale-tuft.png" width="32" height="32" />
 </tile>
</tileset>
