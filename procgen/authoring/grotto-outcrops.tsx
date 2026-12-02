<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="grotto-outcrops" tilewidth="120" tileheight="148" tilecount="5" columns="0" objectalignment="bottomleft">
  <grid orientation="orthogonal" width="32" height="32" />
  <tile id="2" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="grotto-spire" />
      <property name="reserveImage" type="bool" value="true" />
      <property name="spacingPx" type="int" value="4" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/grotto-spire.png" width="64" height="64" />
    <objectgroup>
      <object id="1" name="foot" type="pillar" x="14" y="39" width="34" height="12">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="5" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="grotto-reed-organ" />
      <property name="reserveImage" type="bool" value="true" />
      <property name="spacingPx" type="int" value="6" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/grotto-reed-organ.png" width="120" height="148" />
    <objectgroup>
      <object id="1" name="base" type="pillar" x="10" y="87" width="14" height="9">
        <ellipse />
      </object>
      <object id="2" name="spur" type="pillar" x="22" y="97" width="8" height="8">
        <ellipse />
      </object>
      <object id="3" name="contact" type="pillar" x="34" y="117" width="12" height="9">
        <ellipse />
      </object>
      <object id="4" name="contact" type="pillar" x="52" y="123" width="23" height="13">
        <ellipse />
      </object>
      <object id="5" name="contact" type="pillar" x="71" y="104" width="12" height="11">
        <ellipse />
      </object>
      <object id="6" name="contact" type="pillar" x="47" y="93" width="14" height="10">
        <ellipse />
      </object>
      <object id="7" name="contact" type="pillar" x="84" y="66" width="13" height="9">
        <ellipse />
      </object>
      <object id="8" name="contact" type="pillar" x="72" y="40" width="14" height="9">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="8">
    <properties>
      <property name="reserveImage" type="bool" value="false" />
      <property name="spacingPx" type="int" value="4" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/grotto-cap-pair.png" width="32" height="32" />
  </tile>
  <tile id="11">
    <properties>
      <property name="reserveImage" type="bool" value="false" />
      <property name="spacingPx" type="int" value="4" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/grotto-sulphur-cap.png" width="32" height="32" />
  </tile>
  <tile id="14">
    <properties>
      <property name="reserveImage" type="bool" value="false" />
      <property name="spacingPx" type="int" value="2" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/grotto-pale-tuft.png" width="32" height="32" />
  </tile>
</tileset>
