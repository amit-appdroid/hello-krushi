
var CouponDocumentId = localStorage.getItem("CouponDocumentId");
console.log(CouponDocumentId);

var pagestatus = 0;
var paginationindex = 0;
var originalcollection = [];
var QUERY = firebase.firestore().collection('Coupons');
var lastVisible = null;
var SerialNumber = 0;
var UserListTable = document.getElementById('UserListTable');
var NoProduct = document.getElementById('NoProduct');
var NextBt = document.getElementById("next");
var PrevBt = document.getElementById("previous");
var RenderTableBody = document.getElementById('RenderTableBody');

UserListTable.classList.add('d-none');
NoProduct.classList.remove('d-none');


// async function renderCouponUserFarms() {
//     pagestatus = 0;
//     paginationindex = 0;
//     originalcollection = [];
//     SerialNumber = 0;
//     RenderTableBody.innerHTML = '';
//     firebase.firestore().collection('Coupons').doc(CouponDocumentId).get().then((doc) => {
//         console.log(doc.data());

//         if (doc.data().type === 'shop' && doc.data().subType === 'referral') {
//             console.log('Both')
//             QUERY = firebase.firestore().collection('Coupons').doc(CouponDocumentId);;
//         } else if (doc.data().type === 'shop') {
//             console.log("Sing shop")
//             QUERY = firebase.firestore().collection('Coupons').doc(CouponDocumentId).collection('Users');
//         } else {
//             console.log("Sing sat")
//             QUERY = firebase.firestore().collection('Coupons').doc(CouponDocumentId).collection('UsedFarms');
//         }

//     });
//     QUERY = firebase.firestore().collection('Coupons').doc(CouponDocumentId).collection('UsedFarms');

//     try {
//         const querySnapshot = await QUERY.limit(2).get();
//         console.log(querySnapshot.size);
//         lastVisible = querySnapshot.docs[querySnapshot.size - 1];

//         const collection = await Promise.all(querySnapshot.docs.map(async (doc) => {
//             const userID = doc.data().userID;
//             const userDocSnapshot = await firebase.firestore().collection("Userinfo").where('userID', '==', userID).get();
//             const USERSDOCID = userDocSnapshot.empty ? null : userDocSnapshot.docs[0].id;

//             console.log(USERSDOCID);
//             return {
//                 docid: doc.id,
//                 serNo: ++SerialNumber,
//                 farmID : doc.data().farmID,
//                 userID: doc.data().userID,
//                 USERSDOCID: USERSDOCID,
//                 userName : doc.data().userName,
//                 userContact : doc.data().userContact || doc.data().contact,
//                 ...doc.data(),
//                 USERSDOCID: USERSDOCID
//             };
//         }));

//         if (collection.length > 0) {
//             UserListTable.classList.remove('d-none');
//             NoProduct.classList.add('d-none');
//             PrevBt.classList.remove('d-none');
//             NextBt.classList.remove('d-none');
//             originalcollection[pagestatus] = collection;
//             renderTable(originalcollection, pagestatus);
//         } else {
//             UserListTable.classList.add('d-none');
//             NoProduct.classList.remove('d-none');
//             PrevBt.classList.add('d-none');
//             NextBt.classList.add('d-none');
//         }
//     } catch (error) {
//         console.error("Error fetching data: ", error);
//         UserListTable.classList.add('d-none');
//         NoProduct.classList.remove('d-none');
//         PrevBt.classList.add('d-none');
//         NextBt.classList.add('d-none');
//     }
// }

// async function renderCouponUserFarms() {
//     pagestatus = 0;
//     paginationindex = 0;
//     originalcollection = [];
//     SerialNumber = 0;
//     var collection = [];
//     RenderTableBody.innerHTML = '';
//     try {
//         const doc = await firebase.firestore().collection('Coupons').doc(CouponDocumentId).get();

//         if (doc.exists) {
//             const data = doc.data();
//             if (data.type === 'shop' && data.subType === 'referral') {
//                 QUERY = firebase.firestore().collection('Coupons').doc(CouponDocumentId);
//                 QUERY.onSnapshot(async (snapshot) => {
//                     console.log(snapshot.data().agentDocId);
//                     const Usrs = await firebase.firestore().collection("ShopsAgents").doc(snapshot.data().agentDocId).collection('Users');
//                     const usersQuery = await Usrs.get();
//                     collection = await Promise.all(usersQuery.docs.map(async (doc) => {
//                         const userID = doc.data().userID;
//                         const userDocSnapshot = await firebase.firestore().collection("Userinfo").where('userID', '==', userID).get();
//                         const USERSDOCID = userDocSnapshot.empty ? null : userDocSnapshot.docs[0].id;

//                         console.log(USERSDOCID);
//                         return {
//                             docid: doc.id,
//                             serNo: ++SerialNumber,
//                             ...doc.data(),
//                             USERSDOCID: USERSDOCID
//                         };
//                     }));

//                 });

//             } else if (data.type === 'shop') {
//                 QUERY = firebase.firestore().collection('Coupons').doc(CouponDocumentId).collection('Users');
//                 const querySnapshot = await QUERY.limit(2).get();
//                 console.log(querySnapshot.size);
//                 lastVisible = querySnapshot.docs[querySnapshot.size - 1];

//                 collection = await Promise.all(querySnapshot.docs.map(async (doc) => {
//                     const userID = doc.data().userID;
//                     const userDocSnapshot = await firebase.firestore().collection("Userinfo").where('userID', '==', userID).get();
//                     const USERSDOCID = userDocSnapshot.empty ? null : userDocSnapshot.docs[0].id;
//                     console.log(USERSDOCID);
//                     return {
//                         docid: doc.id,
//                         serNo: ++SerialNumber,
//                         ...doc.data(),
//                         USERSDOCID: USERSDOCID
//                     };
//                 }));
//             } else {
//                 QUERY = firebase.firestore().collection('Coupons').doc(CouponDocumentId).collection('UsedFarms');
//                 const querySnapshot = await QUERY.limit(2).get();
//                 console.log(querySnapshot.size);
//                 lastVisible = querySnapshot.docs[querySnapshot.size - 1];

//                 collection = await Promise.all(querySnapshot.docs.map(async (doc) => {
//                     const userID = doc.data().userID;
//                     const userDocSnapshot = await firebase.firestore().collection("Userinfo").where('userID', '==', userID).get();
//                     const USERSDOCID = userDocSnapshot.empty ? null : userDocSnapshot.docs[0].id;

//                     console.log(USERSDOCID);
//                     return {
//                         docid: doc.id,
//                         serNo: ++SerialNumber,
//                         ...doc.data(),
//                         USERSDOCID: USERSDOCID
//                     };
//                 }));
//             }


//             if (collection.length > 0) {
//                 UserListTable.classList.remove('d-none');
//                 NoProduct.classList.add('d-none');
//                 PrevBt.classList.remove('d-none');
//                 NextBt.classList.remove('d-none');
//                 originalcollection[pagestatus] = collection;
//                 renderTable(originalcollection, pagestatus);
//             } else {
//                 UserListTable.classList.add('d-none');
//                 NoProduct.classList.remove('d-none');
//                 PrevBt.classList.add('d-none');
//                 NextBt.classList.add('d-none');
//             }
//         } else {
//             console.error("No such document!");
//             UserListTable.classList.add('d-none');
//             NoProduct.classList.remove('d-none');
//             PrevBt.classList.add('d-none');
//             NextBt.classList.add('d-none');
//         }
//     } catch (error) {
//         console.error("Error fetching data: ", error);
//         UserListTable.classList.add('d-none');
//         NoProduct.classList.remove('d-none');
//         PrevBt.classList.add('d-none');
//         NextBt.classList.add('d-none');
//     }
// }

// function renderTable(Data, status) {
//     RenderTableBody.innerHTML = '';
//     Data[status].forEach((data) => {
//         $("#RenderTableBody").append(`
//             <tr id="${data.docid}-remove">
//                 <td>${data.serNo}</td>
//                 <td>${data.farmID || ''}</td>
//                 <td style="cursor: pointer;" onclick="clickToOpenUsers('${data.USERSDOCID}')">${data.userName || ''}</td>
//                 <td>${data.userContact || data.contact || ''}</td>
//                 <td>${data.area ? data.area.toFixed(4) : ''}</td>
//             </tr>
//         `);
//     });
// }



// function renderTable(Data, status) {
//     RenderTableBody.innerHTML = '';
//     Data[status].forEach((data) => {
//         $("#RenderTableBody").append(`
//             <tr id="${data.docid}-remove">
//                 <td>${data.serNo}</td>
//                 <td>${data.farmID || ''}</td> 
//                 <td style="cursor: pointer;" onclick="clickToOpenUsers('${data.USERSDOCID}')" >${data.userName || ''}</td>
//                 <td>${data.userContact || ''}</td>
//                 <td>${data.area.toFixed(4) || ''}</td>
//             </tr>    
//         `);
//     })
// }

// async function fetchUserInfo(userID) {
//     const userDocSnapshot = await firebase.firestore().collection("Userinfo").where('userID', '==', userID).get();
//     return userDocSnapshot.empty ? null : userDocSnapshot.docs[0].id;
// }

// async function fetchCollection(QUERY) {
//     const querySnapshot = await QUERY.limit(2).get();
//     lastVisible = querySnapshot.docs[querySnapshot.size - 1];

//     const collection = await Promise.all(querySnapshot.docs.map(async (doc) => {
//         const userID = doc.data().userID;
//         const USERSDOCID = await fetchUserInfo(userID);

//         return {
//             docid: doc.id,
//             serNo: ++SerialNumber,
//             ...doc.data(),
//             USERSDOCID: USERSDOCID
//         };
//     }));
//     return collection;
// }

// async function renderCouponUserFarms() {
//     pagestatus = 0;
//     paginationindex = 0;
//     originalcollection = [];
//     SerialNumber = 0;
//     RenderTableBody.innerHTML = '';
//     let collection = [];

//     try {
//         const doc = await firebase.firestore().collection('Coupons').doc(CouponDocumentId).get();

//         if (doc.exists) {
//             const data = doc.data();
//             let QUERY;

//             if (data.type === 'shop' && data.subType === 'referral') {
//                 QUERY = firebase.firestore().collection('Coupons').doc(CouponDocumentId);
//                 QUERY.onSnapshot(async (snapshot) => {
//                     const agentDocId = snapshot.data().agentDocId;
//                     const Usrs = firebase.firestore().collection("ShopsAgents").doc(agentDocId).collection('Users');
//                     const usersQuery = await Usrs.get();
//                     collection = await Promise.all(usersQuery.docs.map(async (doc) => {
//                         const userID = doc.data().userID;
//                         const USERSDOCID = await fetchUserInfo(userID);

//                         return {
//                             docid: doc.id,
//                             serNo: ++SerialNumber,
//                             ...doc.data(),
//                             USERSDOCID: USERSDOCID
//                         };
//                     }));

//                     processCollection(collection);
//                 });
//                 return; // Exit here since onSnapshot is handling the updates
//             } else if (data.type === 'shop') {
//                 QUERY = firebase.firestore().collection('Coupons').doc(CouponDocumentId).collection('Users');
//             } else {
//                 QUERY = firebase.firestore().collection('Coupons').doc(CouponDocumentId).collection('UsedFarms');
//             }

//             collection = await fetchCollection(QUERY);
//             processCollection(collection);

//         } else {
//             console.error("No such document!");
//             handleNoData();
//         }
//     } catch (error) {
//         console.error("Error fetching data: ", error);
//         handleNoData();
//     }
// }

// function processCollection(collection) {
//     if (collection.length > 0) {
//         UserListTable.classList.remove('d-none');
//         NoProduct.classList.add('d-none');
//         PrevBt.classList.remove('d-none');
//         NextBt.classList.remove('d-none');
//         originalcollection[pagestatus] = collection;
//         renderTable(originalcollection, pagestatus);
//     } else {
//         handleNoData();
//     }
// }

// function handleNoData() {
//     UserListTable.classList.add('d-none');
//     NoProduct.classList.remove('d-none');
//     PrevBt.classList.add('d-none');
//     NextBt.classList.add('d-none');
// }

// function renderTable(Data, status) {
//     RenderTableBody.innerHTML = '';
//     Data[status].forEach((data) => {
//         $("#RenderTableBody").append(`
//             <tr id="${data.docid}-remove">
//                 <td>${data.serNo}</td>
//                 <td>${data.farmID || ''}</td>
//                 <td style="cursor: pointer;" onclick="clickToOpenUsers('${data.USERSDOCID}')">${data.userName || data.name || ''}</td>
//                 <td>${data.userContact || data.contact || ''}</td>
//                 <td>${data.area ? data.area.toFixed(4) : ''}</td>
//             </tr>
//         `);
//     });
// }
// renderCouponUserFarms();

// async function nextPage() {
//     tempcollection = [];



//     if (pagestatus === paginationindex) {
//         paginationindex++;
//         pagestatus++;

//         RenderTableBody.innerHTML = '';
//         let collection = [];

//         try {
//             const doc = await firebase.firestore().collection('Coupons').doc(CouponDocumentId).get();

//             if (doc.exists) {
//                 const data = doc.data();
//                 let QUERY;

//                 if (data.type === 'shop' && data.subType === 'referral') {
//                     QUERY = firebase.firestore().collection('Coupons').doc(CouponDocumentId);
//                     QUERY.onSnapshot(async (snapshot) => {
//                         const agentDocId = snapshot.data().agentDocId;
//                         const Usrs = firebase.firestore().collection("ShopsAgents").doc(agentDocId).collection('Users');
//                         const usersQuery = await Usrs.get();
//                         collection = await Promise.all(usersQuery.docs.map(async (doc) => {
//                             const userID = doc.data().userID;
//                             const USERSDOCID = await fetchUserInfo(userID);

//                             return {
//                                 docid: doc.id,
//                                 serNo: ++SerialNumber,
//                                 ...doc.data(),
//                                 USERSDOCID: USERSDOCID
//                             };
//                         }));

//                         processCollection(collection);
//                     });
//                     return; // Exit here since onSnapshot is handling the updates
//                 } else if (data.type === 'shop') {
//                     QUERY = firebase.firestore().collection('Coupons').doc(CouponDocumentId).collection('Users');
//                 } else {
//                     QUERY = firebase.firestore().collection('Coupons').doc(CouponDocumentId).collection('UsedFarms');
//                 }

//                 collection = await fetchCollection(QUERY);
//                 processCollection(collection);

//             } else {
//                 console.error("No such document!");
//                 handleNoData();
//             }
//         } catch (error) {
//             console.error("Error fetching data: ", error);
//             handleNoData();
//         }

//     }
//     else {
//         if (orginalcollection.length - 1 !== pagestatus) {
//             RenderTableBody.innerHTML = '';
//             pagestatus++;
//             renderTable(originalcollection, pagestatus + 1);
//             NextBt.disabled = false;
//         }
//         else {
//             NextBt.disabled = true;
//             swal("There is no data is available")
//         }
//         console.log(pagestatus)


//     }
//     PrevBt.disabled = false;
// }


async function fetchUserInfo(userID) {
    const userDocSnapshot = await firebase.firestore().collection("Userinfo").where('userID', '==', userID).get();
    return userDocSnapshot.empty ? null : userDocSnapshot.docs[0].id;
}

async function fetchCollection(QUERY, limit, lastVisible = null) {
    let query = QUERY.limit(limit);
    if (lastVisible) {
        query = query.startAfter(lastVisible);
    }

    const querySnapshot = await query.get();
    const lastVisibleDoc = querySnapshot.docs[querySnapshot.size - 1];

    const collection = await Promise.all(querySnapshot.docs.map(async (doc) => {
        const userID = doc.data().userID;
        const USERSDOCID = await fetchUserInfo(userID);

        return {
            docid: doc.id,
            serNo: ++SerialNumber,
            ...doc.data(),
            USERSDOCID: USERSDOCID
        };
    }));

    return { collection, lastVisibleDoc };
}

async function renderCouponUserFarms() {
    pagestatus = 0;
    paginationindex = 0;
    originalcollection = [];
    SerialNumber = 0;
    let collection = [];

    try {
        const doc = await firebase.firestore().collection('Coupons').doc(CouponDocumentId).get();

        if (doc.exists) {
            const data = doc.data();
            console.log(doc.data());
            if (data.type === 'shop' && data.subType === 'referral') {
                QUERY = firebase.firestore().collection('Coupons').doc(CouponDocumentId).collection("Users");
            } else if (data.type === 'shop') {
                QUERY = firebase.firestore().collection('Coupons').doc(CouponDocumentId).collection('Users');
            } else {
                QUERY = firebase.firestore().collection('Coupons').doc(CouponDocumentId).collection('UsedFarms');
            }

            const result = await fetchCollection(QUERY, 2);
            collection = result.collection;
            lastVisible = result.lastVisibleDoc;
            // console.log(collection, lastVisible);
            processCollection(collection);

        } else {
            console.error("No such document!");
            handleNoData();
        }
    } catch (error) {
        console.error("Error fetching data: ", error);
        handleNoData();
    }
}

function processCollection(collection) {
    if (collection.length > 0) {
        UserListTable.classList.remove('d-none');
        NoProduct.classList.add('d-none');
        PrevBt.classList.remove('d-none');
        NextBt.classList.remove('d-none');
        originalcollection[pagestatus] = collection;
        renderTable(originalcollection, pagestatus);
    } else {
        handleNoData();
    }
}

function handleNoData() {
    UserListTable.classList.add('d-none');
    NoProduct.classList.remove('d-none');
    PrevBt.classList.add('d-none');
    NextBt.classList.add('d-none');
}

function renderTable(Data, status) {
    RenderTableBody.innerHTML = '';
    Data[status].forEach((data) => {
        $("#RenderTableBody").append(`
            <tr id="${data.docid}-remove">
                <th>${data.serNo}</th>
                <td>${data.farmID || ''}</td>
                <td style="cursor: pointer;" onclick="clickToOpenUsers('${data.USERSDOCID}')">${data.userName || data.name || ''}</td>
                <td>${data.userContact || data.contact || ''}</td>
                <td>${data.area ? data.area.toFixed(4) : ''}</td>
            </tr>
        `);
    });
}

renderCouponUserFarms();


async function nextPage() {
    if (pagestatus === paginationindex) {
        paginationindex++;
        pagestatus++;
        let collection = [];

        try {
            const doc = await firebase.firestore().collection('Coupons').doc(CouponDocumentId).get();

            if (doc.exists) {
                const data = doc.data();
                if (data.type === 'shop' && data.subType === 'referral') {
                    QUERY = firebase.firestore().collection('Coupons').doc(CouponDocumentId).collection("Users");
                } else if (data.type === 'shop') {
                    QUERY = firebase.firestore().collection('Coupons').doc(CouponDocumentId).collection('Users');
                } else {
                    QUERY = firebase.firestore().collection('Coupons').doc(CouponDocumentId).collection('UsedFarms');
                }

                const result = await fetchCollection(QUERY, 2, lastVisible);
                collection = result.collection;
                lastVisible = result.lastVisibleDoc;
                console.log(collection.length)
                if (collection.length === 0) {
                    NextBt.disabled = true;
                    swal("There is no data is available");
                } else {
                    processCollection(collection);
                }

            } else {
                console.error("No such document!");
                // handleNoData();
            }
        } catch (error) {
            console.error("Error fetching data: ", error);
            // handleNoData();
        }
    } else {
        if (originalcollection.length - 1 !== pagestatus) {
            renderTable(originalcollection, pagestatus);
            pagestatus++;
            NextBt.disabled = false;
        } else {
            NextBt.disabled = true;
            swal("There is no data available");
        }
    }

    PrevBt.disabled = false;
}

function prevPage() {
    if (pagestatus > 0) {
        pagestatus--;
        renderTable(originalcollection, pagestatus);
        NextBt.disabled = false;
    }

    if (pagestatus === 0) {
        PrevBt.disabled = true;
    }
}


function clickToOpenUsers(docid) {
    localStorage.setItem("userDocId", docid);
    window.location.href = `../userProfile.html`;
}


function previousPage() {

    NextBt.disabled = false;
    if (pagestatus > 0) {
        RenderTableBody.innerHTML = '';
        pagestatus--;
        renderTable(originalcollection, pagestatus);
        if (originalcollection.length === 1 && pagestatus === 0) {
            NextBt.disabled = true;
        } else {
            NextBt.disabled = false;
        }
    }

    if (pagestatus === 0) {
        PrevBt.disabled = true;
    }

};

