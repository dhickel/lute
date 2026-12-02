<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="timber-market-workyards" columns="0" tilewidth="94" tileheight="62" tilecount="3">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="timber-market-potters-bench" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="mixed" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/timber-market-potters-bench.png" width="83" height="50" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="34" width="25" height="12" />
      <object id="2" name="contact" type="foundation" x="29" y="29" width="42" height="12" />
      <object id="3" name="contact" type="round" x="69" y="33" width="13" height="12">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="timber-market-goods-inspection" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/timber-market-goods-inspection.png" width="94" height="62" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="46" width="42" height="12" />
      <object id="2" name="contact" type="foundation" x="51" y="24" width="15" height="15" />
      <object id="3" name="contact" type="foundation" x="64" y="40" width="17" height="12" />
      <object id="4" name="contact" type="foundation" x="79" y="24" width="13" height="17" />
    </objectgroup>
  </tile>
  <tile id="2" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="timber-market-coopers-yard" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="mixed" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/timber-market-coopers-yard.png" width="86" height="55" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="2" y="28" width="19" height="14">
        <ellipse />
      </object>
      <object id="2" name="contact" type="round" x="13" y="40" width="12" height="9">
        <ellipse />
      </object>
      <object id="3" name="contact" type="foundation" x="27" y="21" width="16" height="14" />
      <object id="4" name="contact" type="foundation" x="39" y="38" width="19" height="14" />
      <object id="5" name="contact" type="foundation" x="58" y="24" width="12" height="12" />
      <object id="6" name="contact" type="round" x="67" y="36" width="17" height="15">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
</tileset>
